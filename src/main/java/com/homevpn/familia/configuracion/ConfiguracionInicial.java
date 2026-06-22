package com.homevpn.familia.configuracion;

import com.homevpn.familia.usuario.EstadoUsuario;
import com.homevpn.familia.usuario.RolUsuario;
import com.homevpn.familia.usuario.Usuario;
import com.homevpn.familia.usuario.UsuarioRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/*
 Esta clase crea datos iniciales para desarrollo.

 Por ahora crea un usuario administrador inicial:
 usuario: admin
 contrasena: admin123

 Importante:
 En producción esta contraseña se debe cambiar.
*/
@Configuration
public class ConfiguracionInicial {

    @Bean
    public CommandLineRunner crearAdministradorInicial(
            UsuarioRepositorio usuarioRepositorio,
            PasswordEncoder codificadorContrasena
    ) {
        return args -> {
            String nombreUsuarioAdmin = "admin";

            boolean existeAdministrador = usuarioRepositorio.existsByNombreUsuario(nombreUsuarioAdmin);

            if (!existeAdministrador) {
                Usuario administrador = new Usuario(
                        "Administrador HomeVPN",
                        nombreUsuarioAdmin,
                        codificadorContrasena.encode("admin123"),
                        "000000000",
                        RolUsuario.ADMIN,
                        EstadoUsuario.ACTIVO
                );

                usuarioRepositorio.save(administrador);

                System.out.println("==============================================");
                System.out.println("Administrador inicial creado correctamente");
                System.out.println("Usuario: admin");
                System.out.println("Contrasena temporal: admin123");
                System.out.println("IMPORTANTE: Cambiar esta contrasena despues");
                System.out.println("==============================================");
            } else {
                System.out.println("Administrador inicial ya existe. No se creo otro usuario admin.");
            }
        };
    }
}