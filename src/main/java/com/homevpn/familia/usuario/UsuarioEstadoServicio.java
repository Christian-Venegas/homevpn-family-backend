package com.homevpn.familia.usuario;

import com.homevpn.familia.dispositivo.Dispositivo;
import com.homevpn.familia.dispositivo.DispositivoRepositorio;
import com.homevpn.familia.dispositivo.DispositivoRespuesta;
import com.homevpn.familia.dispositivo.EstadoDispositivo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/*
 Servicio para consultar el estado del usuario autenticado.

 Este servicio no modifica datos.
 Solo construye una respuesta útil para la app Android.
*/
@Service
public class UsuarioEstadoServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final DispositivoRepositorio dispositivoRepositorio;

    public UsuarioEstadoServicio(
            UsuarioRepositorio usuarioRepositorio,
            DispositivoRepositorio dispositivoRepositorio
    ) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.dispositivoRepositorio = dispositivoRepositorio;
    }

    @Transactional(readOnly = true)
    public UsuarioEstadoRespuesta obtenerEstadoActual(String nombreUsuarioAutenticado) {
        Usuario usuario = usuarioRepositorio.findByNombreUsuario(nombreUsuarioAutenticado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario autenticado no encontrado"
                ));

        List<Dispositivo> dispositivos = dispositivoRepositorio.findByUsuarioOrderByRegistradoEnDesc(usuario);

        List<DispositivoRespuesta> dispositivosRespuesta = dispositivos
                .stream()
                .map(DispositivoRespuesta::new)
                .toList();

        boolean usuarioActivo = usuario.getEstado() == EstadoUsuario.ACTIVO;

        boolean tieneDispositivoAprobado = dispositivos
                .stream()
                .anyMatch(dispositivo -> dispositivo.getEstado() == EstadoDispositivo.APROBADO);

        boolean puedeRegistrarDispositivo = dispositivos
                .stream()
                .noneMatch(dispositivo -> dispositivo.getEstado() == EstadoDispositivo.APROBADO);

        boolean puedeConectarVpn = usuarioActivo && tieneDispositivoAprobado;

        String mensaje = construirMensaje(
                usuarioActivo,
                dispositivos.isEmpty(),
                tieneDispositivoAprobado,
                puedeConectarVpn
        );

        return new UsuarioEstadoRespuesta(
                new UsuarioRespuesta(usuario),
                dispositivosRespuesta,
                tieneDispositivoAprobado,
                puedeRegistrarDispositivo,
                puedeConectarVpn,
                mensaje
        );
    }

    private String construirMensaje(
            boolean usuarioActivo,
            boolean noTieneDispositivos,
            boolean tieneDispositivoAprobado,
            boolean puedeConectarVpn
    ) {
        if (!usuarioActivo) {
            return "Tu cuenta no está activa. Contacta al administrador.";
        }

        if (noTieneDispositivos) {
            return "Tu cuenta está activa, pero todavía no registraste ningún dispositivo.";
        }

        if (!tieneDispositivoAprobado) {
            return "Tu dispositivo todavía no está aprobado por el administrador.";
        }

        if (puedeConectarVpn) {
            return "Tu cuenta y dispositivo están listos para conectar la VPN.";
        }

        return "Estado no determinado.";
    }
}