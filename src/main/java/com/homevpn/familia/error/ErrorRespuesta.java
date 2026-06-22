package com.homevpn.familia.error;

import java.time.LocalDateTime;
import java.util.List;

/*
 DTO estándar para responder errores en formato JSON.

 La app Android podrá leer:
 - codigo
 - mensaje
 - estadoHttp
 - ruta
 - fecha
 - detalles
*/
public class ErrorRespuesta {

    private String codigo;
    private String mensaje;
    private int estadoHttp;
    private String ruta;
    private LocalDateTime fecha;
    private List<String> detalles;

    public ErrorRespuesta() {
    }

    public ErrorRespuesta(
            String codigo,
            String mensaje,
            int estadoHttp,
            String ruta,
            LocalDateTime fecha,
            List<String> detalles
    ) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.estadoHttp = estadoHttp;
        this.ruta = ruta;
        this.fecha = fecha;
        this.detalles = detalles;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public int getEstadoHttp() {
        return estadoHttp;
    }

    public String getRuta() {
        return ruta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public List<String> getDetalles() {
        return detalles;
    }
}
