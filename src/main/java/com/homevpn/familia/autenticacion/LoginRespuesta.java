package com.homevpn.familia.autenticacion;

import com.homevpn.familia.usuario.EstadoUsuario;
import com.homevpn.familia.usuario.RolUsuario;

/*
 DTO que devuelve el backend cuando el login es correcto.
*/
public class LoginRespuesta {

    private String token;
    private String tipoToken;
    private String nombreUsuario;
    private RolUsuario rol;
    private EstadoUsuario estado;
    private long expiracionMinutos;

    public LoginRespuesta() {
    }

    public LoginRespuesta(
            String token,
            String tipoToken,
            String nombreUsuario,
            RolUsuario rol,
            EstadoUsuario estado,
            long expiracionMinutos
    ) {
        this.token = token;
        this.tipoToken = tipoToken;
        this.nombreUsuario = nombreUsuario;
        this.rol = rol;
        this.estado = estado;
        this.expiracionMinutos = expiracionMinutos;
    }

    public String getToken() {
        return token;
    }

    public String getTipoToken() {
        return tipoToken;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public EstadoUsuario getEstado() {
        return estado;
    }

    public long getExpiracionMinutos() {
        return expiracionMinutos;
    }
}