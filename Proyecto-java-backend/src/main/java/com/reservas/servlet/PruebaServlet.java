package com.reservas.servlet;

import com.reservas.util.ConexionBD;
import com.reservas.util.RespuestaJson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

// Controlador HTTP de diagnostico expuesto en la ruta /api/prueba para validar la conexion con Supabase
@WebServlet("/api/prueba")
public class PruebaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Map<String, String> resultado = new HashMap<>();

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            resultado.put("estado", "ok");
            resultado.put("mensaje", "Conexion a Supabase exitosa");
            RespuestaJson.enviar(response, 200, resultado);
        } catch (Exception e) {
            resultado.put("estado", "error");
            resultado.put("mensaje", e.getMessage());
            RespuestaJson.enviar(response, 500, resultado);
        }
    }
}