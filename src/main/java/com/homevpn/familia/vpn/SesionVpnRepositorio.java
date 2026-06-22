package com.homevpn.familia.vpn;

import com.homevpn.familia.dispositivo.Dispositivo;
import com.homevpn.familia.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SesionVpnRepositorio extends JpaRepository<SesionVpn, Long> {

    Optional<SesionVpn> findFirstByUsuarioAndEstadoOrderByConectadoEnDesc(
            Usuario usuario,
            EstadoSesionVpn estado
    );

    Optional<SesionVpn> findFirstByDispositivoAndEstadoOrderByConectadoEnDesc(
            Dispositivo dispositivo,
            EstadoSesionVpn estado
    );

    List<SesionVpn> findByUsuarioOrderByCreadoEnDesc(Usuario usuario);

    List<SesionVpn> findByEstadoOrderByConectadoEnDesc(EstadoSesionVpn estado);

    @Query("""
            select s
            from SesionVpn s
            join fetch s.usuario
            join fetch s.dispositivo
            order by s.creadoEn desc
            """)
    List<SesionVpn> listarTodasParaAdmin();
}