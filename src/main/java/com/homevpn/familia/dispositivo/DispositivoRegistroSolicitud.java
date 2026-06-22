package com.homevpn.familia.dispositivo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 DTO para registrar un dispositivo desde la app Android.
*/
public class DispositivoRegistroSolicitud {

    @NotBlank(message = "El appDeviceId es obligatorio")
    @Size(max = 150, message = "El appDeviceId no debe superar 150 caracteres")
    private String appDeviceId;

    @Size(max = 120, message = "El nombre del dispositivo no debe superar 120 caracteres")
    private String nombreDispositivo;

    @Size(max = 120, message = "El modelo del dispositivo no debe superar 120 caracteres")
    private String modeloDispositivo;

    @Size(max = 50, message = "La version de Android no debe superar 50 caracteres")
    private String versionAndroid;

    /*
     Campo opcional por ahora.
     Más adelante aquí llegará la clave pública WireGuard generada por la app.
    */
    private String clavePublicaVpn;

    public DispositivoRegistroSolicitud() {
    }

    public String getAppDeviceId() {
        return appDeviceId;
    }

    public void setAppDeviceId(String appDeviceId) {
        this.appDeviceId = appDeviceId;
    }

    public String getNombreDispositivo() {
        return nombreDispositivo;
    }

    public void setNombreDispositivo(String nombreDispositivo) {
        this.nombreDispositivo = nombreDispositivo;
    }

    public String getModeloDispositivo() {
        return modeloDispositivo;
    }

    public void setModeloDispositivo(String modeloDispositivo) {
        this.modeloDispositivo = modeloDispositivo;
    }

    public String getVersionAndroid() {
        return versionAndroid;
    }

    public void setVersionAndroid(String versionAndroid) {
        this.versionAndroid = versionAndroid;
    }

    public String getClavePublicaVpn() {
        return clavePublicaVpn;
    }

    public void setClavePublicaVpn(String clavePublicaVpn) {
        this.clavePublicaVpn = clavePublicaVpn;
    }
}