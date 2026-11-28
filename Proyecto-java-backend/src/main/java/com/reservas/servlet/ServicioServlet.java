package com.reservas.servlet;

import com.reservas.dao.NegocioDAO;
import com.reservas.dao.ServicioDAO;
import com.reservas.modelo.Servicio;
import com.reservas.util.RespuestaJson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

// Controlador HTTP encargado de gestionar los servicios ofrecidos por cada negocio en la ruta /api/servicios
@WebServlet("/api/servicios")
public class ServicioServlet extends HttpServlet {

    private final ServicioDAO servicioDAO = new ServicioDAO();
    private final NegocioDAO negocioDAO = new NegocioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String negocioIdTexto = request.getParameter("negocioId");

        if (negocioIdTexto == null) {
            RespuestaJson.enviarMensaje(response, 400, "Falta el parametro negocioId");
            return;
        }

        try {
            int negocioId = Integer.parseInt(negocioIdTexto);
            List<Servicio> servicios = servicioDAO.listarServiciosPorNegocio(negocioId);
            RespuestaJson.enviar(response, 200, servicios);

        } catch (NumberFormatException e) {
            RespuestaJson.enviarMensaje(response, 400, "negocioId debe ser un numero");
        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Servicio servicio = RespuestaJson.leerJson(request, Servicio.class);

        if (servicio == null || RespuestaJson.estaVacio(servicio.getNombre()) || servicio.getNegocioId() <= 0) {
            RespuestaJson.enviarMensaje(response, 400, "El nombre y el negocioId son obligatorios");
            return;
        }

        if (servicio.getDuracionMin() <= 0) {
            RespuestaJson.enviarMensaje(response, 400, "La duracion debe ser mayor a 0 minutos");
            return;
        }

        if (servicio.getPrecio() < 0) {
            RespuestaJson.enviarMensaje(response, 400, "El precio no puede ser negativo");
            return;
        }

        try {
            if (negocioDAO.buscarNegocioPorId(servicio.getNegocioId()) == null) {
                RespuestaJson.enviarMensaje(response, 404, "El negocio no existe");
                return;
            }

            int idNuevo = servicioDAO.crearServicio(servicio);
            servicio.setId(idNuevo);
            RespuestaJson.enviar(response, 201, servicio);

        } catch (SQLException e) {
            RespuestaJson.enviarMensaje(response, 500, "Error en la base de datos: " + e.getMessage());
        }
    }
}