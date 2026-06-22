package com.homevpn.familia.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.homevpn.familia.error.ErrorRespuesta;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/*
 Maneja errores cuando el usuario SÍ está autenticado,
 pero NO tiene permisos suficientes.

 Ejemplo:
 - Usuario FAMILIAR intentando acceder a /api/admin/**
*/
@Component
public class ManejadorAccesoDenegado implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public ManejadorAccesoDenegado(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {

        ErrorRespuesta error = new ErrorRespuesta(
                "PROHIBIDO",
                "No tienes permisos para acceder a este recurso.",
                HttpStatus.FORBIDDEN.value(),
                request.getRequestURI(),
                LocalDateTime.now(),
                List.of("Se requiere un rol o permiso superior")
        );

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), error);
    }
}