package com.reservas.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Filtro HTTP que intercepta todas las solicitudes entrantes dirigidas a las rutas /api/* antes de llegar a los servlets
// Configura las cabeceras de intercambio de recursos de origen cruzado (CORS) para permitir que el frontend consuma la API desde otro puerto o dominio
@WebFilter(urlPatterns = "/api/*")
public class CorsFiltro implements Filter {

    // Intercepta cada peticion HTTP para inyectar los permisos de acceso y gestionar las solicitudes previas de verificacion
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Convierte los objetos genericos de peticion y respuesta a sus equivalentes HTTP especificos
        HttpServletRequest peticion = (HttpServletRequest) request;
        HttpServletResponse respuesta = (HttpServletResponse) response;

        // Define los origenes, metodos HTTP y cabeceras permitidas en la comunicacion entre cliente y servidor
        // En entorno de desarrollo se utiliza asterisco para aceptar peticiones desde cualquier origen
        respuesta.setHeader("Access-Control-Allow-Origin", "*");
        respuesta.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        respuesta.setHeader("Access-Control-Allow-Headers", "Content-Type");

        // Los navegadores envian primero una peticion de tipo OPTIONS (preflight) para verificar permisos antes de enviar datos
        // Cuando se detecta este metodo se responde de inmediato con codigo 200 OK sin continuar hacia el servlet
        if ("OPTIONS".equalsIgnoreCase(peticion.getMethod())) {
            respuesta.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // Continua el flujo normal de ejecucion enviando la peticion y respuesta al siguiente filtro o servlet destino
        chain.doFilter(request, response);
    }
}