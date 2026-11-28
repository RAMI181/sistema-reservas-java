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

// Controlador HTTP encargado de gestionar el inicio de sesion de usuarios mediante peticiones POST a /api/login
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario datosIngresados = RespuestaJson.leerJson(request, Usuario.class);

        if (datosIngresados == null || RespuestaJson.estaVacio(datosIngresados.getEmail())
                || RespuestaJson.estaVacio(datosIngresados.getPassword())) {
            RespuestaJson.enviarMensaje(response, 400, "Email y password son obligatorios");
            return;
        }

        try {
            Usuario usuario = usuarioDAO.buscarUsuarioPorEmailYPassword(
                    datosIngresados.getEmail(),
                    datosIngresados.getPassword()
            );

            if (usuario == null) {
                RespuestaJson.enviarMensaje(response, 401, "Email o contrasena incorrectos");
                return;
            }

            usuario.setPassword(null);
            RespuestaJson.enviar(response, 200, usuario);

        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }
}