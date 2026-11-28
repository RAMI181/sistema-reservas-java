package com.reservas.dao;

import com.reservas.modelo.Negocio;
import com.reservas.util.ConexionBD;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

// Clase de acceso a datos encargada de ejecutar consultas SQL sobre la tabla negocios en PostgreSQL
public class NegocioDAO {

    // Inserta un nuevo registro de negocio en la base de datos y retorna el identificador generado
    public int crearNegocio(Negocio negocio) throws SQLException {
        String sql = "INSERT INTO negocios (usuario_id, nombre, categoria, direccion, descripcion) "
                + "VALUES (?, ?, ?, ?, ?)";

        return ConexionBD.ejecutarInsercionConId(sql, sentencia -> {
            sentencia.setInt(1, negocio.getUsuarioId());
            sentencia.setString(2, negocio.getNombre());
            sentencia.setString(3, negocio.getCategoria());
            sentencia.setString(4, negocio.getDireccion());
            sentencia.setString(5, negocio.getDescripcion());
        });
    }

    // Consulta y retorna la lista completa de negocios registrados ordenados alfabeticamente por nombre
    public List<Negocio> listarTodosLosNegocios() throws SQLException {
        String sql = "SELECT * FROM negocios ORDER BY nombre";
        return ConexionBD.consultarLista(sql, null, this::armarNegocio);
    }

    // Consulta y retorna los negocios que pertenecen a un usuario propietario especifico
    public List<Negocio> listarNegociosPorUsuario(int usuarioId) throws SQLException {
        String sql = "SELECT * FROM negocios WHERE usuario_id = ? ORDER BY nombre";
        return ConexionBD.consultarLista(sql, sentencia -> sentencia.setInt(1, usuarioId), this::armarNegocio);
    }

    // Busca un negocio especifico por su identificador unico y retorna null si no existe
    public Negocio buscarNegocioPorId(int id) throws SQLException {
        String sql = "SELECT * FROM negocios WHERE id = ?";
        return ConexionBD.consultarUno(sql, sentencia -> sentencia.setInt(1, id), this::armarNegocio);
    }

    // Mapea las columnas de la fila actual del ResultSet hacia un objeto Negocio
    private Negocio armarNegocio(ResultSet resultado) throws SQLException {
        Negocio negocio = new Negocio();
        negocio.setId(resultado.getInt("id"));
        negocio.setUsuarioId(resultado.getInt("usuario_id"));
        negocio.setNombre(resultado.getString("nombre"));
        negocio.setCategoria(resultado.getString("categoria"));
        negocio.setDireccion(resultado.getString("direccion"));
        negocio.setDescripcion(resultado.getString("descripcion"));
        return negocio;
    }
}