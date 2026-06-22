package com.homevpn.familia.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/*
 Repositorio para acceder a la tabla usuarios.

 JpaRepository ya trae métodos como:
 - findAll()
 - findById()
 - save()
 - delete()
 - count()
*/
public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    boolean existsByNombreUsuario(String nombreUsuario);
}