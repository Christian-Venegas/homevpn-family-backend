package com.homevpn.familia.dispositivo;

import com.homevpn.familia.usuario.Usuario;
import com.homevpn.familia.usuario.UsuarioRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homevpn.familia.vpn.SesionVpnServicio;

import java.time.LocalDateTime;
import java.util.List;

/*
 Servicio que contiene las reglas de negocio para dispositivos.
*/
@Service
public class DispositivoServicio {

    private final DispositivoRepositorio dispositivoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final SesionVpnServicio sesionVpnServicio;


    public DispositivoServicio(
            DispositivoRepositorio dispositivoRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            SesionVpnServicio sesionVpnServicio
    ) {
        this.dispositivoRepositorio = dispositivoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.sesionVpnServicio = sesionVpnServicio;
    }

    /*
     Registra un dispositivo para el usuario autenticado.

     Reglas:
     - Si el appDeviceId ya existe y pertenece al mismo usuario, devuelve el dispositivo existente.
     - Si el appDeviceId ya existe y pertenece a otro usuario, se rechaza.
     - El nuevo dispositivo inicia como PENDIENTE.
    */
    @Transactional
    public DispositivoRespuesta registrarDispositivo(
            String nombreUsuarioAutenticado,
            DispositivoRegistroSolicitud solicitud
    ) {
        Usuario usuario = obtenerUsuarioPorNombre(nombreUsuarioAutenticado);

        var dispositivoExistente = dispositivoRepositorio.findByAppDeviceId(
                solicitud.getAppDeviceId()
        );

        if (dispositivoExistente.isPresent()) {
            Dispositivo dispositivo = dispositivoExistente.get();

            boolean perteneceAlMismoUsuario = dispositivo.getUsuario()
                    .getNombreUsuario()
                    .equals(usuario.getNombreUsuario());

            if (!perteneceAlMismoUsuario) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Este dispositivo ya está registrado con otra cuenta"
                );
            }

            if (dispositivo.getEstado() == EstadoDispositivo.DESVINCULADO ||
                    dispositivo.getEstado() == EstadoDispositivo.RECHAZADO) {

                dispositivo.setEstado(EstadoDispositivo.PENDIENTE);
                dispositivo.setNombreDispositivo(solicitud.getNombreDispositivo());
                dispositivo.setModeloDispositivo(solicitud.getModeloDispositivo());
                dispositivo.setVersionAndroid(solicitud.getVersionAndroid());
                dispositivo.setClavePublicaVpn(solicitud.getClavePublicaVpn());
                dispositivo.setUltimoContactoEn(LocalDateTime.now());

                dispositivo.setAprobadoEn(null);
                dispositivo.setRechazadoEn(null);
                dispositivo.setRevocadoEn(null);
                dispositivo.setIpVpn(null);

                return new DispositivoRespuesta(dispositivo);
            }

            if (dispositivo.getEstado() == EstadoDispositivo.REVOCADO) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Este dispositivo fue bloqueado. Contacta al administrador para reactivar el acceso"
                );
            }

            dispositivo.setUltimoContactoEn(LocalDateTime.now());

            return new DispositivoRespuesta(dispositivo);
        }

        long dispositivosAprobados = dispositivoRepositorio.countByUsuarioAndEstado(
                usuario,
                EstadoDispositivo.APROBADO
        );

        long dispositivosPendientes = dispositivoRepositorio.countByUsuarioAndEstado(
                usuario,
                EstadoDispositivo.PENDIENTE
        );

        if (dispositivosAprobados >= 1 || dispositivosPendientes >= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La cuenta ya tiene un dispositivo registrado o pendiente de aprobación"
            );
        }

        Dispositivo nuevoDispositivo = new Dispositivo(
                solicitud.getAppDeviceId(),
                usuario,
                solicitud.getNombreDispositivo(),
                solicitud.getModeloDispositivo(),
                solicitud.getVersionAndroid(),
                solicitud.getClavePublicaVpn()
        );

        nuevoDispositivo.setUltimoContactoEn(LocalDateTime.now());

        Dispositivo guardado = dispositivoRepositorio.save(nuevoDispositivo);

        return new DispositivoRespuesta(guardado);
    }

    @Transactional(readOnly = true)
    public List<DispositivoRespuesta> listarMisDispositivos(String nombreUsuarioAutenticado) {
        Usuario usuario = obtenerUsuarioPorNombre(nombreUsuarioAutenticado);

        return dispositivoRepositorio.findByUsuarioOrderByRegistradoEnDesc(usuario)
                .stream()
                .map(DispositivoRespuesta::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DispositivoRespuesta> listarTodos() {
        return dispositivoRepositorio.findAllByOrderByRegistradoEnDesc()
                .stream()
                .map(DispositivoRespuesta::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DispositivoRespuesta> listarPendientes() {
        return dispositivoRepositorio.findByEstadoOrderByRegistradoEnDesc(EstadoDispositivo.PENDIENTE)
                .stream()
                .map(DispositivoRespuesta::new)
                .toList();
    }

    @Transactional
    public DispositivoRespuesta aprobarDispositivo(Long dispositivoId) {
        Dispositivo dispositivo = obtenerDispositivoPorId(dispositivoId);

        if (dispositivo.getEstado() == EstadoDispositivo.REVOCADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede aprobar un dispositivo revocado"
            );
        }

        long dispositivosAprobados = dispositivoRepositorio.countByUsuarioAndEstado(
                dispositivo.getUsuario(),
                EstadoDispositivo.APROBADO
        );

        boolean esteDispositivoYaEstabaAprobado = dispositivo.getEstado() == EstadoDispositivo.APROBADO;

        if (dispositivosAprobados >= 1 && !esteDispositivoYaEstabaAprobado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El usuario ya tiene un dispositivo aprobado. Revoca el anterior antes de aprobar otro."
            );
        }

        dispositivo.setEstado(EstadoDispositivo.APROBADO);
        dispositivo.setAprobadoEn(LocalDateTime.now());
        dispositivo.setRechazadoEn(null);
        dispositivo.setRevocadoEn(null);

        if (dispositivo.getIpVpn() == null || dispositivo.getIpVpn().isBlank()) {
            dispositivo.setIpVpn(generarIpVpnTemporal(dispositivo.getId()));
        }

        return new DispositivoRespuesta(dispositivo);
    }

    @Transactional
    public DispositivoRespuesta rechazarDispositivo(Long dispositivoId) {
        Dispositivo dispositivo = obtenerDispositivoPorId(dispositivoId);

        if (dispositivo.getEstado() == EstadoDispositivo.APROBADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede rechazar un dispositivo ya aprobado. Si quieres quitar acceso, usa revocar."
            );
        }

        if (dispositivo.getEstado() == EstadoDispositivo.REVOCADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede rechazar un dispositivo revocado"
            );
        }

        dispositivo.setEstado(EstadoDispositivo.RECHAZADO);
        dispositivo.setRechazadoEn(LocalDateTime.now());

        return new DispositivoRespuesta(dispositivo);
    }

    @Transactional
    public DispositivoRespuesta revocarDispositivo(Long dispositivoId) {
        Dispositivo dispositivo = obtenerDispositivoPorId(dispositivoId);

        dispositivo.setEstado(EstadoDispositivo.REVOCADO);
        dispositivo.setRevocadoEn(LocalDateTime.now());

        sesionVpnServicio.cerrarSesionActivaPorDispositivoRevocado(dispositivo);

        return new DispositivoRespuesta(dispositivo);
    }

    @Transactional
    public DispositivoRespuesta reactivarDispositivo(Long dispositivoId) {
        Dispositivo dispositivo = obtenerDispositivoPorId(dispositivoId);

        if (dispositivo.getEstado() != EstadoDispositivo.REVOCADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se puede reactivar un dispositivo revocado"
            );
        }

        long dispositivosAprobados = dispositivoRepositorio.countByUsuarioAndEstado(
                dispositivo.getUsuario(),
                EstadoDispositivo.APROBADO
        );

        if (dispositivosAprobados >= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El usuario ya tiene un dispositivo aprobado. Revoca el anterior antes de reactivar este."
            );
        }

        dispositivo.setEstado(EstadoDispositivo.APROBADO);
        dispositivo.setAprobadoEn(LocalDateTime.now());
        dispositivo.setRechazadoEn(null);
        dispositivo.setRevocadoEn(null);

        if (dispositivo.getIpVpn() == null || dispositivo.getIpVpn().isBlank()) {
            dispositivo.setIpVpn(generarIpVpnTemporal(dispositivo.getId()));
        }

        return new DispositivoRespuesta(dispositivo);
    }


    private Usuario obtenerUsuarioPorNombre(String nombreUsuario) {
        return usuarioRepositorio.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario autenticado no encontrado"
                ));
    }

    private Dispositivo obtenerDispositivoPorId(Long dispositivoId) {
        return dispositivoRepositorio.findById(dispositivoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dispositivo no encontrado"
                ));
    }

    /*
     IP temporal para simular la futura IP interna de WireGuard.
     Más adelante reemplazaremos esto por un asignador real de IPs VPN.
    */
    private String generarIpVpnTemporal(Long dispositivoId) {
        long ultimoOcteto = dispositivoId + 1;

        if (ultimoOcteto > 254) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No hay IP VPN temporal disponible para este dispositivo"
            );
        }

        return "10.8.0." + ultimoOcteto;
    }

    @Transactional
    public DispositivoRespuesta desvincularDispositivo(Long id) {
        Dispositivo dispositivo = obtenerDispositivoPorId(id);

        dispositivo.setEstado(EstadoDispositivo.DESVINCULADO);
        dispositivo.setRevocadoEn(LocalDateTime.now());

        sesionVpnServicio.cerrarSesionActivaPorDispositivoRevocado(dispositivo);

        return new DispositivoRespuesta(dispositivo);
    }
}