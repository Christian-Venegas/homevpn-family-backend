package com.homevpn.familia.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.homevpn.familia.error.ErrorRespuesta;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/*
 Filtro que revisa si la petición trae un token JWT.

 Si trae:
 Authorization: Bearer TOKEN

 Entonces valida el token y autentica al usuario en Spring Security.
*/
@Component
public class FiltroJwtAutenticacion extends OncePerRequestFilter {

    private final JwtServicio jwtServicio;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;

    public FiltroJwtAutenticacion(
            JwtServicio jwtServicio,
            UserDetailsService userDetailsService,
            ObjectMapper objectMapper
    ) {
        this.jwtServicio = jwtServicio;
        this.userDetailsService = userDetailsService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest solicitud,
            HttpServletResponse respuesta,
            FilterChain cadenaFiltros
    ) throws ServletException, IOException {

        String ruta = solicitud.getServletPath();

        /*
         Evitamos interferir con H2 Console.
        */
        if (ruta.startsWith("/h2-console")) {
            cadenaFiltros.doFilter(solicitud, respuesta);
            return;
        }

        String cabeceraAutorizacion = solicitud.getHeader("Authorization");

        if (cabeceraAutorizacion == null || !cabeceraAutorizacion.startsWith("Bearer ")) {
            cadenaFiltros.doFilter(solicitud, respuesta);
            return;
        }

        String token = cabeceraAutorizacion.substring(7);

        try {
            String nombreUsuario = jwtServicio.extraerNombreUsuario(token);

            boolean noExisteAutenticacionActual =
                    SecurityContextHolder.getContext().getAuthentication() == null;

            if (nombreUsuario != null && noExisteAutenticacionActual) {
                UserDetails usuarioDetalles = userDetailsService.loadUserByUsername(nombreUsuario);

                if (jwtServicio.esTokenValido(token, usuarioDetalles)) {
                    UsernamePasswordAuthenticationToken tokenAutenticacion =
                            new UsernamePasswordAuthenticationToken(
                                    usuarioDetalles,
                                    null,
                                    usuarioDetalles.getAuthorities()
                            );

                    tokenAutenticacion.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(solicitud)
                    );

                    SecurityContextHolder.getContext().setAuthentication(tokenAutenticacion);
                }
            }

            cadenaFiltros.doFilter(solicitud, respuesta);

        } catch (JwtException | IllegalArgumentException errorToken) {
            responderTokenInvalido(solicitud, respuesta);
        }
    }

    private void responderTokenInvalido(
            HttpServletRequest solicitud,
            HttpServletResponse respuesta
    ) throws IOException {

        ErrorRespuesta error = new ErrorRespuesta(
                "NO_AUTORIZADO",
                "Token JWT inválido o expirado",
                HttpStatus.UNAUTHORIZED.value(),
                solicitud.getRequestURI(),
                LocalDateTime.now(),
                List.of("Vuelve a iniciar sesión para obtener un token válido")
        );

        respuesta.setStatus(HttpStatus.UNAUTHORIZED.value());
        respuesta.setContentType("application/json");
        respuesta.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(respuesta.getWriter(), error);
    }
}