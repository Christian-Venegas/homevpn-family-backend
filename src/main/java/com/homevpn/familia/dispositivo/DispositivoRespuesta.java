package com.homevpn.familia.dispositivo;

import java.time.LocalDateTime;

/*
 DTO para devolver datos del dispositivo al frontend o app Android.

 No exponemos clavePublicaVpn por ahora.
 La clave pública no es tan sensible como una clave privada, pero no necesitamos devolverla.
*/
public class DispositivoRespuesta {

    private Long id;
    private Long usuarioId;
    private String nombreUsuario;
    private String appDeviceId;
    private String nombreDispositivo;
    private String modeloDispositivo;
    private String versionAndroid;
    private String ipVpn;
    private EstadoDispositivo estado;
    private LocalDateTime registradoEn;
    private LocalDateTime aprobadoEn;
    private LocalDateTime rechazadoEn;
    private LocalDateTime revocadoEn;
    private LocalDateTime ultimoContactoEn;

    public DispositivoRespuesta() {
    }

    public DispositivoRespuesta(Dispositivo dispositivo) {
        this.id = dispositivo.getId();
        this.usuarioId = dispositivo.getUsuario().getId();
        this.nombreUsuario = dispositivo.getUsuario().getNombreUsuario();
        this.appDeviceId = dispositivo.getAppDeviceId();
        this.nombreDispositivo = dispositivo.getNombreDispositivo();
        this.modeloDispositivo = dispositivo.getModeloDispositivo();
        this.versionAndroid = dispositivo.getVersionAndroid();
        this.ipVpn = dispositivo.getIpVpn();
        this.estado = dispositivo.getEstado();
        this.registradoEn = dispositivo.getRegistradoEn();
        this.aprobadoEn = dispositivo.getAprobadoEn();
        this.rechazadoEn = dispositivo.getRechazadoEn();
        this.revocadoEn = dispositivo.getRevocadoEn();
        this.ultimoContactoEn = dispositivo.getUltimoContactoEn();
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

    public String getAppDeviceId() {
        return appDeviceId;
    }

    public String getNombreDispositivo() {
        return nombreDispositivo;
    }

    public String getModeloDispositivo() {
        return modeloDispositivo;
    }

    public String getVersionAndroid() {
        return versionAndroid;
    }

    public String getIpVpn() {
        return ipVpn;
    }

    public EstadoDispositivo getEstado() {
        return estado;
    }

    public LocalDateTime getRegistradoEn() {
        return registradoEn;
    }

    public LocalDateTime getAprobadoEn() {
        return aprobadoEn;
    }

    public LocalDateTime getRechazadoEn() {
        return rechazadoEn;
    }

    public LocalDateTime getRevocadoEn() {
        return revocadoEn;
    }

    public LocalDateTime getUltimoContactoEn() {
        return ultimoContactoEn;
    }
}