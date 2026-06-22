package com.homevpn.familia.usuario;

import com.homevpn.familia.dispositivo.DispositivoRespuesta;

import java.util.List;

/*
 DTO que representa el estado actual del usuario autenticado.

 Este DTO será muy útil para la app Android porque le permitirá saber:
 - datos del usuario
 - dispositivos registrados
 - si tiene dispositivo aprobado
 - si puede conectar la VPN
*/
public class UsuarioEstadoRespuesta {

    private UsuarioRespuesta usuario;
    private List<DispositivoRespuesta> dispositivos;
    private boolean tieneDispositivoAprobado;
    private boolean puedeRegistrarDispositivo;
    private boolean puedeConectarVpn;
    private String mensaje;

    public UsuarioEstadoRespuesta() {
    }

    public UsuarioEstadoRespuesta(
            UsuarioRespuesta usuario,
            List<DispositivoRespuesta> dispositivos,
            boolean tieneDispositivoAprobado,
            boolean puedeRegistrarDispositivo,
            boolean puedeConectarVpn,
            String mensaje
    ) {
        this.usuario = usuario;
        this.dispositivos = dispositivos;
        this.tieneDispositivoAprobado = tieneDispositivoAprobado;
        this.puedeRegistrarDispositivo = puedeRegistrarDispositivo;
        this.puedeConectarVpn = puedeConectarVpn;
        this.mensaje = mensaje;
    }

    public UsuarioRespuesta getUsuario() {
        return usuario;
    }

    public List<DispositivoRespuesta> getDispositivos() {
        return dispositivos;
    }

    public boolean isTieneDispositivoAprobado() {
        return tieneDispositivoAprobado;
    }

    public boolean isPuedeRegistrarDispositivo() {
        return puedeRegistrarDispositivo;
    }

    public boolean isPuedeConectarVpn() {
        return puedeConectarVpn;
    }

    public String getMensaje() {
        return mensaje;
    }
}