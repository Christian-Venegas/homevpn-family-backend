package com.homevpn.familia.usuario;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import java.time.LocalDateTime;

/*
 Servicio con reglas de negocio para usuarios.

 Este servicio será usado por el controlador administrativo de usuarios.
*/
@Service
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder codificadorContrasena;

    public UsuarioServicio(
            UsuarioRepositorio usuarioRepositorio,
            PasswordEncoder codificadorContrasena
    ) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.codificadorContrasena = codificadorContrasena;
    }

    /*
     Lista todos los usuarios registrados.
    */
    @Transactional(readOnly = true)
    public List<UsuarioRespuesta> listarUsuarios() {
        return usuarioRepositorio.findAll()
                .stream()
                .map(UsuarioRespuesta::new)
                .toList();
    }

    /*
     Obtiene un usuario por ID.
    */
    @Transactional(readOnly = true)
    public UsuarioRespuesta obtenerUsuarioPorId(Long id) {
        Usuario usuario = buscarUsuarioPorId(id);

        return new UsuarioRespuesta(usuario);
    }

    /*
     Crea un usuario familiar.

     Reglas:
     - El nombreUsuario se guarda en minúsculas.
     - No se permite duplicar nombreUsuario.
     - La contraseña se guarda cifrada.
     - El rol siempre será FAMILIAR.
     - El estado inicial será ACTIVO.
    */
    @Transactional
    public UsuarioRespuesta crearUsuarioFamiliar(CrearUsuarioSolicitud solicitud) {
        String nombreUsuarioNormalizado = normalizarNombreUsuario(solicitud.getNombreUsuario());

        boolean existeUsuario = usuarioRepositorio.existsByNombreUsuario(nombreUsuarioNormalizado);

        if (existeUsuario) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese nombre de usuario"
            );
        }

        Usuario usuario = new Usuario(
                solicitud.getNombresCompletos().trim(),
                nombreUsuarioNormalizado,
                codificadorContrasena.encode(solicitud.getContrasena()),
                limpiarTextoOpcional(solicitud.getTelefono()),
                RolUsuario.FAMILIAR,
                EstadoUsuario.ACTIVO
        );

        if (solicitud.getFechaExpiracion() == null) {
            usuario.setFechaExpiracion(null);
        } else {
            LocalDateTime fechaExpiracion = solicitud.getFechaExpiracion()
                    .atTime(23, 59, 59);

            usuario.setFechaExpiracion(fechaExpiracion);
        }

        Usuario usuarioGuardado = usuarioRepositorio.save(usuario);

        return new UsuarioRespuesta(usuarioGuardado);
    }

    /*
     Actualiza datos básicos de un usuario.
    */
    @Transactional
    public UsuarioRespuesta actualizarUsuario(Long id, ActualizarUsuarioSolicitud solicitud) {
        Usuario usuario = buscarUsuarioPorId(id);

        usuario.setNombresCompletos(solicitud.getNombresCompletos().trim());
        usuario.setTelefono(limpiarTextoOpcional(solicitud.getTelefono()));
        usuario.setFechaExpiracion(solicitud.getFechaExpiracion());

        return new UsuarioRespuesta(usuario);
    }

    /*
     Activa un usuario.
    */
    @Transactional
    public UsuarioRespuesta activarUsuario(Long id) {
        Usuario usuario = buscarUsuarioPorId(id);

        usuario.setEstado(EstadoUsuario.ACTIVO);

        return new UsuarioRespuesta(usuario);
    }

    /*
     Suspende un usuario familiar.

     Por seguridad, evitamos suspender al administrador principal.
    */
    @Transactional
    public UsuarioRespuesta suspenderUsuario(Long id) {
        Usuario usuario = buscarUsuarioPorId(id);

        validarQueNoSeaAdministradorPrincipal(usuario, "suspender");

        usuario.setEstado(EstadoUsuario.SUSPENDIDO);

        return new UsuarioRespuesta(usuario);
    }

    /*
     Bloquea un usuario familiar.

     Por seguridad, evitamos bloquear al administrador principal.
    */
    @Transactional
    public UsuarioRespuesta bloquearUsuario(Long id) {
        Usuario usuario = buscarUsuarioPorId(id);

        validarQueNoSeaAdministradorPrincipal(usuario, "bloquear");

        usuario.setEstado(EstadoUsuario.BLOQUEADO);

        return new UsuarioRespuesta(usuario);
    }

    /*
     Busca usuario por ID o lanza error 404.
    */
    private Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    /*
     Normaliza nombres de usuario para evitar duplicados como:
     Tio_Luis
     tio_luis
     tio_luis con espacios
    */
    private String normalizarNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre de usuario es obligatorio"
            );
        }

        return nombreUsuario.trim().toLowerCase();
    }

    /*
     Limpia textos opcionales.
     Si llega null, devuelve null.
     Si llega con espacios, lo recorta.
    */
    private String limpiarTextoOpcional(String texto) {
        if (texto == null) {
            return null;
        }

        String textoLimpio = texto.trim();

        if (textoLimpio.isEmpty()) {
            return null;
        }

        return textoLimpio;
    }

    /*
     Evita que por error se suspenda o bloquee el administrador principal.
    */
    private void validarQueNoSeaAdministradorPrincipal(Usuario usuario, String accion) {
        if (usuario.getRol() == RolUsuario.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se permite " + accion + " al usuario administrador principal"
            );
        }
    }

    @Transactional
    public UsuarioRespuesta renovarUsuario(
            Long usuarioId,
            RenovarUsuarioSolicitud solicitud
    ) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));

        if (solicitud.getFechaExpiracion() == null) {
            usuario.setFechaExpiracion(null);
        } else {
            LocalDateTime fechaExpiracion = solicitud.getFechaExpiracion()
                    .atTime(23, 59, 59);

            usuario.setFechaExpiracion(fechaExpiracion);
        }

        return new UsuarioRespuesta(usuario);
    }

    @Transactional
    public UsuarioRespuesta restablecerContrasena(
            Long usuarioId,
            RestablecerContrasenaSolicitud solicitud
    ) {
        Usuario usuario = buscarUsuarioPorId(usuarioId);

        validarQueNoSeaAdministradorPrincipal(usuario, "restablecer la contraseña");

        if (solicitud.getNuevaContrasena() == null ||
                solicitud.getNuevaContrasena().trim().length() < 6) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La nueva contraseña debe tener al menos 6 caracteres"
            );
        }

        usuario.setContrasenaHash(
                codificadorContrasena.encode(solicitud.getNuevaContrasena().trim())
        );

        return new UsuarioRespuesta(usuario);
    }



}