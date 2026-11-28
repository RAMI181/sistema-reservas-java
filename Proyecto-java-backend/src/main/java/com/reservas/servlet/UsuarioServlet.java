package com.reservas.servlet;

import com.reservas.dao.UsuarioDAO;
import com.reservas.modelo.Usuario;
import com.reservas.util.RespuestaJson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

// Controlador HTTP encargado de gestionar el registro de nuevos usuarios en la ruta /api/usuarios
@WebServlet("/api/usuarios")
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = RespuestaJson.leerJson(request, Usuario.class);

        if (usuario == null || RespuestaJson.estaVacio(usuario.getNombre())
                || RespuestaJson.estaVacio(usuario.getEmail())
                || RespuestaJson.estaVacio(usuario.getPassword())) {
            RespuestaJson.enviarMensaje(response, 400, "Nombre, email y password son obligatorios");
            return;
        }

        if (!"CLIENTE".equals(usuario.getRol()) && !"NEGOCIO".equals(usuario.getRol())) {
            RespuestaJson.enviarMensaje(response, 400, "El rol debe ser CLIENTE o NEGOCIO");
            return;
        }

        try {
            if (usuarioDAO.buscarUsuarioPorEmail(usuario.getEmail()) != null) {
                RespuestaJson.enviarMensaje(response, 409, "Ese email ya esta registrado");
                return;
            }

            int idNuevo = usuarioDAO.registrarUsuario(usuario);
            usuario.setId(idNuevo);
            usuario.setPassword(null);
            RespuestaJson.enviar(response, 201, usuario);

        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }
}