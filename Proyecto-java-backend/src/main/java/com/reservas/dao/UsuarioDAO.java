package com.reservas.dao;

import com.reservas.modelo.Usuario;
import com.reservas.util.ConexionBD;
import java.sql.ResultSet;
import java.sql.SQLException;

// Clase de acceso a datos encargada de gestionar las operaciones SQL sobre la tabla usuarios en PostgreSQL
public class UsuarioDAO {

    // Inserta un nuevo registro de usuario en la base de datos y retorna el identificador primario generado
    public int registrarUsuario(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, email, password, rol) VALUES (?, ?, ?, ?)";

        return ConexionBD.ejecutarInsercionConId(sql, sentencia -> {
            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getEmail());
            sentencia.setString(3, usuario.getPassword());
            sentencia.setString(4, usuario.getRol());
        });
    }

    // Busca un usuario que coincida exactamente con el correo electronico y la clave proporcionados
    public Usuario buscarUsuarioPorEmailYPassword(String email, String password) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE email = ? AND password = ?";
        return ConexionBD.consultarUno(sql, sentencia -> {
            sentencia.setString(1, email);
            sentencia.setString(2, password);
        }, this::armarUsuario);
    }

    // Consulta si existe un usuario registrado con un correo electronico especifico
    public Usuario buscarUsuarioPorEmail(String email) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE email = ?";
        return ConexionBD.consultarUno(sql, sentencia -> sentencia.setString(1, email), this::armarUsuario);
    }

    // Busca un usuario especifico mediante su identificador primario unico y retorna null si no existe
    public Usuario buscarUsuarioPorId(int id) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        return ConexionBD.consultarUno(sql, sentencia -> sentencia.setInt(1, id), this::armarUsuario);
    }

    // Mapea las columnas de la fila actual del ResultSet hacia una instancia de Usuario
    private Usuario armarUsuario(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(resultado.getInt("id"));
        usuario.setNombre(resultado.getString("nombre"));
        usuario.setEmail(resultado.getString("email"));
        usuario.setPassword(resultado.getString("password"));
        usuario.setRol(resultado.getString("rol"));
        return usuario;
    }
}