package com.homevpn.familia.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.homevpn.familia.error.ErrorRespuesta;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/*
 Maneja errores cuando el usuario NO está autenticado.

 Ejemplos:
 - No envió token.
 - Envió token inválido.
 - Envió token expirado.
 - Intenta entrar a /api/usuario/** o /api/admin/** sin autenticación.
*/
@Component
public class ManejadorAutenticacionJwt implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public ManejadorAutenticacionJwt(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {

        ErrorRespuesta error = new ErrorRespuesta(
                "NO_AUTORIZADO",
                "No estás autenticado. Inicia sesión y envía un token válido.",
                HttpStatus.UNAUTHORIZED.value(),
                request.getRequestURI(),
                LocalDateTime.now(),
                List.of("Token JWT ausente, inválido o expirado")
        );

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), error);
    }
}