package com.homevpn.familia.vpn;

import java.time.LocalDateTime;

/*
 DTO de respuesta para exponer informacion de una sesion VPN.

 No exponemos informacion sensible.
 Solo datos utiles para la app Android o panel admin.
*/
public class SesionVpnRespuesta {

    private Long id;
    private Long usuarioId;
    private String nombreUsuario;
    private Long dispositivoId;
    private String appDeviceId;
    private String nombreDispositivo;
    private EstadoSesionVpn estado;
    private String ipVpn;
    private LocalDateTime conectadoEn;
    private LocalDateTime desconectadoEn;
    private Long bytesEnviados;
    private Long bytesRecibidos;
    private String motivoDesconexion;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;

    public SesionVpnRespuesta() {
    }

    public SesionVpnRespuesta(SesionVpn sesionVpn) {
        this.id = sesionVpn.getId();

        this.usuarioId = sesionVpn.getUsuario().getId();
        this.nombreUsuario = sesionVpn.getUsuario().getNombreUsuario();

        this.dispositivoId = sesionVpn.getDispositivo().getId();
        this.appDeviceId = sesionVpn.getDispositivo().getAppDeviceId();
        this.nombreDispositivo = sesionVpn.getDispositivo().getNombreDispositivo();

        this.estado = sesionVpn.getEstado();
        this.ipVpn = sesionVpn.getIpVpn();
        this.conectadoEn = sesionVpn.getConectadoEn();
        this.desconectadoEn = sesionVpn.getDesconectadoEn();
        this.bytesEnviados = sesionVpn.getBytesEnviados();
        this.bytesRecibidos = sesionVpn.getBytesRecibidos();
        this.motivoDesconexion = sesionVpn.getMotivoDesconexion();
        this.creadoEn = sesionVpn.getCreadoEn();
        this.actualizadoEn = sesionVpn.getActualizadoEn();
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public Long getDispositivoId() {
        return dispositivoId;
    }

    public String getAppDeviceId() {
        return appDeviceId;
    }

    public String getNombreDispositivo() {
        return nombreDispositivo;
    }

    public EstadoSesionVpn getEstado() {
        return estado;
    }

    public String getIpVpn() {
        return ipVpn;
    }

    public LocalDateTime getConectadoEn() {
        return conectadoEn;
    }

    public LocalDateTime getDesconectadoEn() {
        return desconectadoEn;
    }

    public Long getBytesEnviados() {
        return bytesEnviados;
    }

    public Long getBytesRecibidos() {
        return bytesRecibidos;
    }

    public String getMotivoDesconexion() {
        return motivoDesconexion;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }
}