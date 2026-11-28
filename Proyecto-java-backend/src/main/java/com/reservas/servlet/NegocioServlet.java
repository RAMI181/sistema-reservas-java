package com.reservas.servlet;

import com.reservas.dao.NegocioDAO;
import com.reservas.dao.UsuarioDAO;
import com.reservas.modelo.Negocio;
import com.reservas.modelo.Usuario;
import com.reservas.util.RespuestaJson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

// Controlador HTTP encargado de gestionar las operaciones sobre negocios en la ruta /api/negocios
@WebServlet("/api/negocios")
public class NegocioServlet extends HttpServlet {

    private final NegocioDAO negocioDAO = new NegocioDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String usuarioIdTexto = request.getParameter("usuarioId");

        try {
            List<Negocio> negocios = (usuarioIdTexto == null)
                    ? negocioDAO.listarTodosLosNegocios()
                    : negocioDAO.listarNegociosPorUsuario(Integer.parseInt(usuarioIdTexto));

            RespuestaJson.enviar(response, 200, negocios);

        } catch (NumberFormatException e) {
            RespuestaJson.enviarMensaje(response, 400, "usuarioId debe ser un numero");
        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Negocio negocio = RespuestaJson.leerJson(request, Negocio.class);

        if (negocio == null || RespuestaJson.estaVacio(negocio.getNombre()) || negocio.getUsuarioId() <= 0) {
            RespuestaJson.enviarMensaje(response, 400, "El nombre y el usuarioId son obligatorios");
            return;
        }

        try {
            Usuario dueno = usuarioDAO.buscarUsuarioPorId(negocio.getUsuarioId());
            if (dueno == null) {
                RespuestaJson.enviarMensaje(response, 404, "El usuario no existe");
                return;
            }
            if (!"NEGOCIO".equals(dueno.getRol())) {
                RespuestaJson.enviarMensaje(response, 403, "Solo los usuarios con rol NEGOCIO pueden crear negocios");
                return;
            }

            int idNuevo = negocioDAO.crearNegocio(negocio);
            negocio.setId(idNuevo);
            RespuestaJson.enviar(response, 201, negocio);

        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }
}