package com.reservas.util;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

// Clase utilitaria encargada de centralizar la lectura de peticiones JSON, validaciones de texto y envio de respuestas HTTP
public class RespuestaJson {

    // Instancia compartida de Gson para serializar y deserializar objetos en todos los servlets
    private static final Gson gson = new Gson();

    // Configura codificacion UTF-8 en la peticion y convierte el cuerpo JSON hacia la clase solicitada
    public static <T> T leerJson(HttpServletRequest request, Class<T> claseDestino) throws IOException {
        request.setCharacterEncoding("UTF-8");
        return gson.fromJson(request.getReader(), claseDestino);
    }

    // Retorna true cuando una cadena de texto es nula o contiene unicamente espacios en blanco
    public static boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    // Serializa cualquier objeto o coleccion de datos a formato JSON y lo envia con el codigo de estado HTTP indicado
    public static void enviar(HttpServletResponse response, int codigo, Object objeto) throws IOException {
        response.setStatus(codigo);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(gson.toJson(objeto));
    }

    // Construye y envia una respuesta JSON simplificada que contiene unicamente una clave mensaje con texto informativo
    public static void enviarMensaje(HttpServletResponse response, int codigo, String mensaje) throws IOException {
        Map<String, String> cuerpo = new HashMap<>();
        cuerpo.put("mensaje", mensaje);
        enviar(response, codigo, cuerpo);
    }
}