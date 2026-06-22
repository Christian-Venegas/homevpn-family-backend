package com.homevpn.familia.autenticacion;

import com.homevpn.familia.seguridad.JwtServicio;
import com.homevpn.familia.usuario.EstadoUsuario;
import com.homevpn.familia.usuario.Usuario;
import com.homevpn.familia.usuario.UsuarioRepositorio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/*
 Controlador de autenticación.

 Aquí el usuario manda nombreUsuario y contrasena.
 Si las credenciales son correctas, se devuelve un token JWT.
*/
@RestController
@RequestMapping("/api/autenticacion")
public class AutenticacionControlador {

    private final AuthenticationManager authenticationManager;
    private final JwtServicio jwtServicio;
    private final UsuarioRepositorio usuarioRepositorio;

    public AutenticacionControlador(
            AuthenticationManager authenticationManager,
            JwtServicio jwtServicio,
            UsuarioRepositorio usuarioRepositorio
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtServicio = jwtServicio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @PostMapping("/login")
    public LoginRespuesta login(@Valid @RequestBody LoginSolicitud solicitud) {
        try {
            var autenticacion = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            solicitud.getNombreUsuario(),
                            solicitud.getContrasena()
                    )
            );

            UserDetails usuarioDetalles = (UserDetails) autenticacion.getPrincipal();

            Usuario usuario = usuarioRepositorio.findByNombreUsuario(usuarioDetalles.getUsername())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Usuario no encontrado"
                    ));

            if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "El usuario no se encuentra activo"
                );
            }

            String token = jwtServicio.generarToken(usuarioDetalles);

            return new LoginRespuesta(
                    token,
                    "Bearer",
                    usuario.getNombreUsuario(),
                    usuario.getRol(),
                    usuario.getEstado(),
                    jwtServicio.obtenerExpiracionMinutos()
            );

        } catch (BadCredentialsException error) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas"
            );
        } catch (DisabledException error) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario está deshabilitado o no está activo"
            );
        } catch (LockedException error) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario está bloqueado"
            );
        } catch (AuthenticationServiceException error) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No se pudo autenticar al usuario"
            );
        }
    }
}