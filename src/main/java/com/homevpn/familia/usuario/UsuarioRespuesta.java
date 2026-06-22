package com.homevpn.familia.usuario;

import java.time.LocalDateTime;

/*
 DTO de respuesta para mostrar datos del usuario sin exponer la contraseña cifrada.
*/
public class UsuarioRespuesta {

    private Long id;
    private String nombresCompletos;
    private String nombreUsuario;
    private String telefono;
    private RolUsuario rol;
    private EstadoUsuario estado;
    private LocalDateTime fechaExpiracion;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;

    public UsuarioRespuesta() {
    }

    public UsuarioRespuesta(Usuario usuario) {
        this.id = usuario.getId();
        this.nombresCompletos = usuario.getNombresCompletos();
        this.nombreUsuario = usuario.getNombreUsuario();
        this.telefono = usuario.getTelefono();
        this.rol = usuario.getRol();
        this.estado = usuario.getEstado();
        this.fechaExpiracion = usuario.getFechaExpiracion();
        this.creadoEn = usuario.getCreadoEn();
        this.actualizadoEn = usuario.getActualizadoEn();
    }

    public Long getId() {
        return id;
    }

    public String getNombresCompletos() {
        return nombresCompletos;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getTelefono() {
        return telefono;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public EstadoUsuario getEstado() {
        return estado;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }
}