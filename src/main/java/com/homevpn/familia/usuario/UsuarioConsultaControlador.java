package com.homevpn.familia.usuario;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 Controlador administrativo para gestionar usuarios.

 Nota:
 Mantenemos el nombre UsuarioConsultaControlador porque ese archivo ya existe
 en tu proyecto. Más adelante, si quieres, podemos renombrarlo a
 AdminUsuarioControlador.

 Todas estas rutas empiezan con /api/admin/usuarios.
 Como en ConfiguracionSeguridad ya protegimos /api/admin/**,
 estos endpoints requieren token JWT con rol ADMIN.
*/
@RestController
@RequestMapping("/api/admin/usuarios")
public class UsuarioConsultaControlador {

    private final UsuarioServicio usuarioServicio;

    public UsuarioConsultaControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    /*
     Lista todos los usuarios registrados.

     Ejemplo:
     GET /api/admin/usuarios
    */
    @GetMapping
    public List<UsuarioRespuesta> listarUsuarios() {
        return usuarioServicio.listarUsuarios();
    }

    /*
     Obtiene un usuario por su ID.

     Ejemplo:
     GET /api/admin/usuarios/2
    */
    @GetMapping("/{id}")
    public UsuarioRespuesta obtenerUsuarioPorId(@PathVariable Long id) {
        return usuarioServicio.obtenerUsuarioPorId(id);
    }

    /*
     Crea un nuevo usuario familiar.

     Ejemplo:
     POST /api/admin/usuarios

     Body:
     {
       "nombresCompletos": "Tio Luis",
       "nombreUsuario": "tio_luis",
       "contrasena": "tio123456",
       "telefono": "999888777"
     }
    */
    @PostMapping
    public UsuarioRespuesta crearUsuarioFamiliar(
            @Valid @RequestBody CrearUsuarioSolicitud solicitud
    ) {
        return usuarioServicio.crearUsuarioFamiliar(solicitud);
    }

    /*
     Actualiza datos básicos de un usuario.

     No cambia:
     - nombreUsuario
     - contrasena
     - rol

     Ejemplo:
     PUT /api/admin/usuarios/2
    */
    @PutMapping("/{id}")
    public UsuarioRespuesta actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarUsuarioSolicitud solicitud
    ) {
        return usuarioServicio.actualizarUsuario(id, solicitud);
    }

    /*
     Activa un usuario.

     Ejemplo:
     POST /api/admin/usuarios/2/activar
    */
    @PostMapping("/{id}/activar")
    public UsuarioRespuesta activarUsuario(@PathVariable Long id) {
        return usuarioServicio.activarUsuario(id);
    }

    /*
     Suspende un usuario.

     Ejemplo:
     POST /api/admin/usuarios/2/suspender
    */
    @PostMapping("/{id}/suspender")
    public UsuarioRespuesta suspenderUsuario(@PathVariable Long id) {
        return usuarioServicio.suspenderUsuario(id);
    }

    /*
     Bloquea un usuario.

     Ejemplo:
     POST /api/admin/usuarios/2/bloquear
    */
    @PostMapping("/{id}/bloquear")
    public UsuarioRespuesta bloquearUsuario(@PathVariable Long id) {
        return usuarioServicio.bloquearUsuario(id);
    }

    /*
 Renueva o cambia la fecha de expiracion de un usuario familiar.

 Ejemplo:
 POST /api/admin/usuarios/2/renovar
*/
    @PostMapping("/{id}/renovar")
    public UsuarioRespuesta renovarUsuario(
            @PathVariable Long id,
            @RequestBody RenovarUsuarioSolicitud solicitud
    ) {
        return usuarioServicio.renovarUsuario(id, solicitud);
    }

    @PostMapping("/{id}/restablecer-contrasena")
    public UsuarioRespuesta restablecerContrasena(
            @PathVariable Long id,
            @RequestBody RestablecerContrasenaSolicitud solicitud
    ) {
        return usuarioServicio.restablecerContrasena(id, solicitud);
    }

}

