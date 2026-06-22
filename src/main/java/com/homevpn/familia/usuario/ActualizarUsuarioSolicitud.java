package com.homevpn.familia.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/*
 DTO para actualizar datos básicos de un usuario.

 Importante:
 - No actualiza nombreUsuario.
 - No actualiza contraseña.
 - No actualiza rol.
 - Solo actualiza datos generales.
*/
public class ActualizarUsuarioSolicitud {

    @NotBlank(message = "Los nombres completos son obligatorios")
    @Size(max = 150, message = "Los nombres completos no deben superar 150 caracteres")
    private String nombresCompletos;

    @Size(max = 30, message = "El telefono no debe superar 30 caracteres")
    private String telefono;

    private LocalDateTime fechaExpiracion;

    public ActualizarUsuarioSolicitud() {
    }

    public String getNombresCompletos() {
        return nombresCompletos;
    }

    public void setNombresCompletos(String nombresCompletos) {
        this.nombresCompletos = nombresCompletos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }
}