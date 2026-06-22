package com.homevpn.familia.usuario;

import java.time.LocalDate;

/*
 Solicitud para renovar o cambiar la fecha de expiracion de un usuario familiar.

 Si fechaExpiracion viene null:
 - El usuario queda sin expiracion.
*/
public class RenovarUsuarioSolicitud {

    private LocalDate fechaExpiracion;

    public RenovarUsuarioSolicitud() {
    }

    public LocalDate getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(LocalDate fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }
}