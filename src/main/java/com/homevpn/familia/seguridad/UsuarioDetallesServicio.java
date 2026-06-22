package com.homevpn.familia.seguridad;

import com.homevpn.familia.usuario.EstadoUsuario;
import com.homevpn.familia.usuario.Usuario;
import com.homevpn.familia.usuario.UsuarioRepositorio;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/*
 Servicio que le enseña a Spring Security cómo buscar usuarios
 desde nuestra tabla usuarios.

 Esto evita que Spring genere una contraseña temporal automática.
*/
@Service
public class UsuarioDetallesServicio implements UserDetailsService {

    private final UsuarioRepositorio usuarioRepositorio;

    public UsuarioDetallesServicio(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public UserDetails loadUserByUsername(String nombreUsuario) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepositorio.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + nombreUsuario));

        boolean cuentaActiva = usuario.getEstado() == EstadoUsuario.ACTIVO;
        boolean cuentaNoBloqueada = usuario.getEstado() != EstadoUsuario.BLOQUEADO;

        return User.builder()
                .username(usuario.getNombreUsuario())
                .password(usuario.getContrasenaHash())
                .authorities("ROLE_" + usuario.getRol().name())
                .disabled(!cuentaActiva)
                .accountLocked(!cuentaNoBloqueada)
                .build();
    }
}