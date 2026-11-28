package com.reservas.servlet;

import com.reservas.dao.ReservaDAO;
import com.reservas.dao.ServicioDAO;
import com.reservas.dao.UsuarioDAO;
import com.reservas.modelo.Reserva;
import com.reservas.modelo.Servicio;
import com.reservas.util.RespuestaJson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

// Controlador HTTP encargado de gestionar el ciclo de vida de las reservas en la ruta /api/reservas
@WebServlet("/api/reservas")
public class ReservaServlet extends HttpServlet {

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final ServicioDAO servicioDAO = new ServicioDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String clienteIdTexto = request.getParameter("clienteId");
        String negocioIdTexto = request.getParameter("negocioId");

        try {
            List<Reserva> reservas;

            if (clienteIdTexto != null) {
                reservas = reservaDAO.listarReservasPorCliente(Integer.parseInt(clienteIdTexto));
            } else if (negocioIdTexto != null) {
                reservas = reservaDAO.listarReservasPorNegocio(Integer.parseInt(negocioIdTexto));
            } else {
                RespuestaJson.enviarMensaje(response, 400, "Falta el parametro clienteId o negocioId");
                return;
            }

            RespuestaJson.enviar(response, 200, reservas);

        } catch (NumberFormatException e) {
            RespuestaJson.enviarMensaje(response, 400, "Los ids deben ser numeros");
        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Reserva reserva = RespuestaJson.leerJson(request, Reserva.class);

        if (reserva == null || reserva.getClienteId() <= 0 || reserva.getServicioId() <= 0
                || RespuestaJson.estaVacio(reserva.getFecha())
                || RespuestaJson.estaVacio(reserva.getHoraInicio())) {
            RespuestaJson.enviarMensaje(response, 400, "clienteId, servicioId, fecha y horaInicio son obligatorios");
            return;
        }

        try {
            if (usuarioDAO.buscarUsuarioPorId(reserva.getClienteId()) == null) {
                RespuestaJson.enviarMensaje(response, 404, "El cliente no existe");
                return;
            }

            Servicio servicio = servicioDAO.buscarServicioPorId(reserva.getServicioId());
            if (servicio == null) {
                RespuestaJson.enviarMensaje(response, 404, "El servicio no existe");
                return;
            }

            try {
                LocalDate.parse(reserva.getFecha());
                LocalTime horaInicio = LocalTime.parse(reserva.getHoraInicio());
                LocalTime horaFin = horaInicio.plusMinutes(servicio.getDuracionMin());

                if (!horaFin.isAfter(horaInicio)) {
                    RespuestaJson.enviarMensaje(response, 400, "La cita no puede terminar despues de la medianoche");
                    return;
                }

                reserva.setHoraFin(horaFin.toString());

            } catch (DateTimeParseException e) {
                RespuestaJson.enviarMensaje(response, 400, "Formato invalido Usa fecha 2026-12-01 y hora 10:30");
                return;
            }

            boolean fueCreada = reservaDAO.crearReservaSiHayDisponibilidad(reserva);
            if (!fueCreada) {
                RespuestaJson.enviarMensaje(response, 409, "Ese horario ya esta ocupado para este servicio");
                return;
            }

            RespuestaJson.enviarMensaje(response, 201, "Reserva creada correctamente");

        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idTexto = request.getParameter("id");
        String nuevoEstado = request.getParameter("estado");

        if (idTexto == null || nuevoEstado == null) {
            RespuestaJson.enviarMensaje(response, 400, "Faltan los parametros id y estado");
            return;
        }

        if (!"CONFIRMADA".equals(nuevoEstado) && !"CANCELADA".equals(nuevoEstado)) {
            RespuestaJson.enviarMensaje(response, 400, "El estado debe ser CONFIRMADA o CANCELADA");
            return;
        }

        try {
            int reservaId = Integer.parseInt(idTexto);
            boolean seModifico = reservaDAO.cambiarEstadoDeReserva(reservaId, nuevoEstado);

            if (!seModifico) {
                RespuestaJson.enviarMensaje(response, 404, "La reserva no existe");
                return;
            }

            RespuestaJson.enviarMensaje(response, 200, "Estado actualizado a " + nuevoEstado);

        } catch (NumberFormatException e) {
            RespuestaJson.enviarMensaje(response, 400, "El id debe ser un numero");
        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }
}