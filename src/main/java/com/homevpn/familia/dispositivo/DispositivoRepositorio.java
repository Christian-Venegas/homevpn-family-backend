package com.homevpn.familia.dispositivo;

import com.homevpn.familia.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/*
 Repositorio para consultar y guardar dispositivos.
*/
public interface DispositivoRepositorio extends JpaRepository<Dispositivo, Long> {

    Optional<Dispositivo> findByAppDeviceId(String appDeviceId);

    List<Dispositivo> findByUsuarioOrderByRegistradoEnDesc(Usuario usuario);

    List<Dispositivo> findByEstadoOrderByRegistradoEnDesc(EstadoDispositivo estado);

    List<Dispositivo> findAllByOrderByRegistradoEnDesc();

    long countByUsuarioAndEstado(Usuario usuario, EstadoDispositivo estado);
}