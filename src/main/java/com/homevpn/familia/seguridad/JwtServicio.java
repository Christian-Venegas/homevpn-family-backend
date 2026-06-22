package com.homevpn.familia.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/*
 Servicio encargado de crear y validar tokens JWT.
*/
@Service
public class JwtServicio {

    @Value("${seguridad.jwt.secreto}")
    private String secreto;

    @Value("${seguridad.jwt.expiracion-minutos}")
    private long expiracionMinutos;

    public String generarToken(UserDetails usuarioDetalles) {
        Map<String, Object> claims = new HashMap<>();

        claims.put(
                "autoridades",
                usuarioDetalles.getAuthorities()
                        .stream()
                        .map(Object::toString)
                        .toList()
        );

        Date fechaActual = new Date();
        Date fechaExpiracion = new Date(fechaActual.getTime() + expiracionMinutos * 60 * 1000);

        return Jwts.builder()
                .claims(claims)
                .subject(usuarioDetalles.getUsername())
                .issuedAt(fechaActual)
                .expiration(fechaExpiracion)
                .signWith(obtenerClaveFirma())
                .compact();
    }

    public String extraerNombreUsuario(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    public boolean esTokenValido(String token, UserDetails usuarioDetalles) {
        String nombreUsuario = extraerNombreUsuario(token);

        return nombreUsuario.equals(usuarioDetalles.getUsername()) && !estaTokenExpirado(token);
    }

    public long obtenerExpiracionMinutos() {
        return expiracionMinutos;
    }

    private boolean estaTokenExpirado(String token) {
        Date fechaExpiracion = extraerClaim(token, Claims::getExpiration);
        return fechaExpiracion.before(new Date());
    }

    private <T> T extraerClaim(String token, Function<Claims, T> resolverClaims) {
        Claims claims = extraerTodosLosClaims(token);
        return resolverClaims.apply(claims);
    }

    private Claims extraerTodosLosClaims(String token) {
        return Jwts.parser()
                .verifyWith(obtenerClaveFirma())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey obtenerClaveFirma() {
        return Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }
}