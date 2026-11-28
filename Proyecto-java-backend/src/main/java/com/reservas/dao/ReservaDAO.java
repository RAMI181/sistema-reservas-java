package com.reservas.dao;

import com.reservas.modelo.Reserva;
import com.reservas.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// Clase de acceso a datos encargada de gestionar las operaciones SQL sobre la tabla reservas en PostgreSQL
// Implementa tambien la validacion sincronizada de disponibilidad para evitar cruces de horario en un mismo servicio
public class ReservaDAO {

    // Objeto de bloqueo utilizado para sincronizar hilos concurrentes durante la reserva de horarios
    private static final Object candado = new Object();

    // Consulta SELECT base con uniones JOIN para obtener los nombres descriptivos de servicio, negocio y cliente
    private static final String CONSULTA_BASE_LISTADO =
            "SELECT r.id, r.cliente_id, r.servicio_id, r.fecha, r.hora_inicio, r.hora_fin, r.estado, "
            + "s.nombre AS nombre_servicio, n.nombre AS nombre_negocio, u.nombre AS nombre_cliente "
            + "FROM reservas r "
            + "JOIN servicios s ON r.servicio_id = s.id "
            + "JOIN negocios n ON s.negocio_id = n.id "
            + "JOIN usuarios u ON r.cliente_id = u.id";

    // Verifica disponibilidad y registra una nueva reserva en estado PENDIENTE si el horario esta libre
    public boolean crearReservaSiHayDisponibilidad(Reserva reserva) throws SQLException {
        synchronized (candado) {
            if (existeCruceDeHorario(
                    reserva.getServicioId(),
                    reserva.getFecha(),
                    reserva.getHoraInicio(),
                    reserva.getHoraFin()
            )) {
                return false;
            }

            String sql = "INSERT INTO reservas (cliente_id, servicio_id, fecha, hora_inicio, hora_fin, estado) "
                    + "VALUES (?, ?, ?, ?, ?, 'PENDIENTE')";

            try (Connection conexion = ConexionBD.obtenerConexion();
                 PreparedStatement sentencia = conexion.prepareStatement(sql)) {

                sentencia.setInt(1, reserva.getClienteId());
                sentencia.setInt(2, reserva.getServicioId());
                sentencia.setDate(3, Date.valueOf(LocalDate.parse(reserva.getFecha())));
                sentencia.setTime(4, Time.valueOf(LocalTime.parse(reserva.getHoraInicio())));
                sentencia.setTime(5, Time.valueOf(LocalTime.parse(reserva.getHoraFin())));
                sentencia.executeUpdate();
            }
            return true;
        }
    }

    // Evalua si existe una reserva activa del mismo servicio en la misma fecha cuyo rango horario se traslape
    private boolean existeCruceDeHorario(int servicioId, String fecha, String horaInicio, String horaFin)
            throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM reservas "
                + "WHERE servicio_id = ? AND fecha = ? AND estado <> 'CANCELADA' "
                + "AND hora_inicio < ? AND hora_fin > ?";

        Integer total = ConexionBD.consultarUno(sql, sentencia -> {
            sentencia.setInt(1, servicioId);
            sentencia.setDate(2, Date.valueOf(LocalDate.parse(fecha)));
            sentencia.setTime(3, Time.valueOf(LocalTime.parse(horaFin)));
            sentencia.setTime(4, Time.valueOf(LocalTime.parse(horaInicio)));
        }, resultado -> resultado.getInt("total"));

        return total != null && total > 0;
    }

    // Consulta y retorna todas las reservas realizadas por un cliente especifico ordenadas por fecha y hora
    public List<Reserva> listarReservasPorCliente(int clienteId) throws SQLException {
        String sql = CONSULTA_BASE_LISTADO + " WHERE r.cliente_id = ? ORDER BY r.fecha, r.hora_inicio";
        return ConexionBD.consultarLista(sql, sentencia -> sentencia.setInt(1, clienteId), this::armarReserva);
    }

    // Consulta y retorna todas las reservas recibidas por un negocio especifico ordenadas por fecha y hora
    public List<Reserva> listarReservasPorNegocio(int negocioId) throws SQLException {
        String sql = CONSULTA_BASE_LISTADO + " WHERE n.id = ? ORDER BY r.fecha, r.hora_inicio";
        return ConexionBD.consultarLista(sql, sentencia -> sentencia.setInt(1, negocioId), this::armarReserva);
    }

    // Actualiza el estado de una reserva existente (CONFIRMADA o CANCELADA)
    public boolean cambiarEstadoDeReserva(int reservaId, String nuevoEstado) throws SQLException {
        String sql = "UPDATE reservas SET estado = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nuevoEstado);
            sentencia.setInt(2, reservaId);
            return sentencia.executeUpdate() > 0;
        }
    }

    // Mapea una fila del ResultSet con sus columnas unidas hacia un objeto Reserva
    private Reserva armarReserva(ResultSet resultado) throws SQLException {
        Reserva reserva = new Reserva();
        reserva.setId(resultado.getInt("id"));
        reserva.setClienteId(resultado.getInt("cliente_id"));
        reserva.setServicioId(resultado.getInt("servicio_id"));
        reserva.setFecha(resultado.getString("fecha"));
        reserva.setHoraInicio(resultado.getString("hora_inicio"));
        reserva.setHoraFin(resultado.getString("hora_fin"));
        reserva.setEstado(resultado.getString("estado"));
        reserva.setNombreServicio(resultado.getString("nombre_servicio"));
        reserva.setNombreNegocio(resultado.getString("nombre_negocio"));
        reserva.setNombreCliente(resultado.getString("nombre_cliente"));
        return reserva;
    }
}