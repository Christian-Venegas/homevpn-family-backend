package com.homevpn.familia.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/*
 DTO para crear un usuario familiar desde el panel administrador.

 Por ahora:
 - Este DTO será usado solo por usuarios ADMIN.
 - Los usuarios creados desde este flujo tendrán rol FAMILIAR.
 - La contraseña se recibirá en texto plano, pero se guardará cifrada con BCrypt.
*/
public class CrearUsuarioSolicitud {

    @NotBlank(message = "Los nombres completos son obligatorios")
    @Size(max = 150, message = "Los nombres completos no deben superar 150 caracteres")
    private String nombresCompletos;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 80, message = "El nombre de usuario no debe superar 80 caracteres")
    private String nombreUsuario;

    @NotBlank(message = "La contrasena es obligatoria")
    @Size(min = 6, max = 100, message = "La contrasena debe tener entre 6 y 100 caracteres")
    private String contrasena;

    @Size(max = 30, message = "El telefono no debe superar 30 caracteres")
    private String telefono;

    /*
     Campo opcional.
     Si está vacío, el usuario no tendrá fecha de expiración por ahora.
    */
    private LocalDate fechaExpiracion;

    public CrearUsuarioSolicitud() {
    }

    public String getNombresCompletos() {
        return nombresCompletos;
    }

    public void setNombresCompletos(String nombresCompletos) {
        this.nombresCompletos = nombresCompletos;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDate getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(LocalDate fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }
}