package com.homevpn.familia.usuario;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 Endpoint para que la app Android consulte el estado del usuario autenticado.

 Requiere token JWT porque la ruta empieza con /api/usuario.
*/
@RestController
public class UsuarioEstadoControlador {

    private final UsuarioEstadoServicio usuarioEstadoServicio;

    public UsuarioEstadoControlador(UsuarioEstadoServicio usuarioEstadoServicio) {
        this.usuarioEstadoServicio = usuarioEstadoServicio;
    }

    /*
     Consulta el estado actual del usuario autenticado.

     Ejemplo:
     GET /api/usuario/estado
    */
    @GetMapping("/api/usuario/estado")
    public UsuarioEstadoRespuesta obtenerEstadoActual(Authentication authentication) {
        return usuarioEstadoServicio.obtenerEstadoActual(authentication.getName());
    }
}