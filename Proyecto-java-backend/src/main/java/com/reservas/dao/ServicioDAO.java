package com.reservas.dao;

import com.reservas.modelo.Servicio;
import com.reservas.util.ConexionBD;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

// Clase de acceso a datos encargada de gestionar las operaciones SQL sobre la tabla servicios en PostgreSQL
public class ServicioDAO {

    // Inserta un nuevo servicio asociado a un negocio y retorna el identificador primario generado
    public int crearServicio(Servicio servicio) throws SQLException {
        String sql = "INSERT INTO servicios (negocio_id, nombre, duracion_min, precio) VALUES (?, ?, ?, ?)";

        return ConexionBD.ejecutarInsercionConId(sql, sentencia -> {
            sentencia.setInt(1, servicio.getNegocioId());
            sentencia.setString(2, servicio.getNombre());
            sentencia.setInt(3, servicio.getDuracionMin());
            sentencia.setDouble(4, servicio.getPrecio());
        });
    }

    // Consulta y retorna todos los servicios que ofrece un negocio especifico ordenados alfabeticamente por nombre
    public List<Servicio> listarServiciosPorNegocio(int negocioId) throws SQLException {
        String sql = "SELECT * FROM servicios WHERE negocio_id = ? ORDER BY nombre";
        return ConexionBD.consultarLista(sql, sentencia -> sentencia.setInt(1, negocioId), this::armarServicio);
    }

    // Busca un servicio especifico por su identificador unico y retorna null si no existe en la base de datos
    public Servicio buscarServicioPorId(int id) throws SQLException {
        String sql = "SELECT * FROM servicios WHERE id = ?";
        return ConexionBD.consultarUno(sql, sentencia -> sentencia.setInt(1, id), this::armarServicio);
    }

    // Mapea las columnas de la fila actual del ResultSet hacia una instancia de Servicio
    private Servicio armarServicio(ResultSet resultado) throws SQLException {
        Servicio servicio = new Servicio();
        servicio.setId(resultado.getInt("id"));
        servicio.setNegocioId(resultado.getInt("negocio_id"));
        servicio.setNombre(resultado.getString("nombre"));
        servicio.setDuracionMin(resultado.getInt("duracion_min"));
        servicio.setPrecio(resultado.getDouble("precio"));
        return servicio;
    }
}