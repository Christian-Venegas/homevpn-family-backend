package com.homevpn.familia;

import com.homevpn.familia.usuario.RolUsuario;
import com.homevpn.familia.usuario.Usuario;
import com.homevpn.familia.usuario.UsuarioRepositorio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FamiliaApplicationTests {

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Test
	void contextoCargaCorrectamente() {
		assertThat(usuarioRepositorio).isNotNull();
	}

	@Test
	void debeCrearAdministradorInicial() {
		Optional<Usuario> administrador = usuarioRepositorio.findByNombreUsuario("admin");

		assertThat(administrador).isPresent();
		assertThat(administrador.get().getRol()).isEqualTo(RolUsuario.ADMIN);
	}
}