package com.homevpn.familia.vpn;

import com.homevpn.familia.dispositivo.Dispositivo;
import com.homevpn.familia.dispositivo.DispositivoRepositorio;
import com.homevpn.familia.dispositivo.EstadoDispositivo;
import com.homevpn.familia.usuario.EstadoUsuario;
import com.homevpn.familia.usuario.Usuario;
import com.homevpn.familia.usuario.UsuarioRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/*
 Servicio principal para manejar sesiones VPN simuladas.

 En esta etapa todavia NO conectamos WireGuard real.
 Solo simulamos la conexion y guardamos la sesion en base de datos.

 Mas adelante este servicio podra llamar scripts, comandos o servicios
 encargados de crear, activar o revocar configuraciones WireGuard.
*/
@Service
public class SesionVpnServicio {

    private final SesionVpnRepositorio sesionVpnRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final DispositivoRepositorio dispositivoRepositorio;

    public SesionVpnServicio(
            SesionVpnRepositorio sesionVpnRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            DispositivoRepositorio dispositivoRepositorio
    ) {
        this.sesionVpnRepositorio = sesionVpnRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.dispositivoRepositorio = dispositivoRepositorio;
    }



    /*
     Conecta una sesion VPN simulada para el usuario autenticado.

     Reglas:
     - El usuario debe existir.
     - El usuario debe estar ACTIVO.
     - Debe tener un dispositivo APROBADO.
     - El dispositivo aprobado debe tener ipVpn.
     - Si ya existe una sesion CONECTADA, se devuelve esa sesion.
     - Si no existe, se crea una nueva sesion CONECTADA.
    */
    @Transactional
    public SesionVpnRespuesta conectarVpn(String nombreUsuarioAutenticado) {
        Usuario usuario = obtenerUsuarioPorNombre(nombreUsuarioAutenticado);

        validarUsuarioActivo(usuario);

        Optional<SesionVpn> sesionActivaExistente =
                sesionVpnRepositorio.findFirstByUsuarioAndEstadoOrderByConectadoEnDesc(
                        usuario,
                        EstadoSesionVpn.CONECTADA
                );

        if (sesionActivaExistente.isPresent()) {
            return new SesionVpnRespuesta(sesionActivaExistente.get());
        }

        Dispositivo dispositivoAprobado = obtenerDispositivoAprobado(usuario);

        validarDispositivoTieneIpVpn(dispositivoAprobado);

        SesionVpn nuevaSesion = new SesionVpn(
                usuario,
                dispositivoAprobado,
                EstadoSesionVpn.CONECTADA,
                dispositivoAprobado.getIpVpn()
        );

        SesionVpn sesionGuardada = sesionVpnRepositorio.save(nuevaSesion);

        return new SesionVpnRespuesta(sesionGuardada);
    }

    /*
     Desconecta la sesion VPN activa del usuario autenticado.

     Reglas:
     - Si no existe sesion CONECTADA, devuelve 404.
     - Si existe, cambia estado a DESCONECTADA.
     - Guarda fecha de desconexion.
     - Guarda motivo de desconexion.
    */
    @Transactional
    public SesionVpnRespuesta desconectarVpn(String nombreUsuarioAutenticado) {
        Usuario usuario = obtenerUsuarioPorNombre(nombreUsuarioAutenticado);

        SesionVpn sesionActiva = sesionVpnRepositorio
                .findFirstByUsuarioAndEstadoOrderByConectadoEnDesc(
                        usuario,
                        EstadoSesionVpn.CONECTADA
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No tienes una sesion VPN activa para desconectar"
                ));

        sesionActiva.setEstado(EstadoSesionVpn.DESCONECTADA);
        sesionActiva.setDesconectadoEn(LocalDateTime.now());
        sesionActiva.setMotivoDesconexion("Desconexion solicitada por el usuario");

        return new SesionVpnRespuesta(sesionActiva);
    }

    /*
     Obtiene la sesion VPN actualmente conectada del usuario autenticado.

     Si no tiene sesion activa, devuelve Optional.empty().
     El controlador del siguiente bloque decidira como responder al cliente.
    */
    @Transactional(readOnly = true)
    public Optional<SesionVpnRespuesta> obtenerSesionActual(String nombreUsuarioAutenticado) {
        Usuario usuario = obtenerUsuarioPorNombre(nombreUsuarioAutenticado);

        return sesionVpnRepositorio
                .findFirstByUsuarioAndEstadoOrderByConectadoEnDesc(
                        usuario,
                        EstadoSesionVpn.CONECTADA
                )
                .map(SesionVpnRespuesta::new);
    }

    /*
     Lista el historial de sesiones VPN del usuario autenticado.
    */
    @Transactional(readOnly = true)
    public List<SesionVpnRespuesta> listarMisSesiones(String nombreUsuarioAutenticado) {
        Usuario usuario = obtenerUsuarioPorNombre(nombreUsuarioAutenticado);

        return sesionVpnRepositorio.findByUsuarioOrderByCreadoEnDesc(usuario)
                .stream()
                .map(SesionVpnRespuesta::new)
                .toList();
    }

    /*
     Lista todas las sesiones VPN para el panel administrador.
    */
        @Transactional(readOnly = true)
        public List<SesionVpnRespuesta> listarTodasSesionesAdmin() {
            return sesionVpnRepositorio.listarTodasParaAdmin()
                    .stream()
                    .map(SesionVpnRespuesta::new)
                    .toList();
        }

    /*
    Cierra la sesion VPN activa de un dispositivo cuando el administrador revoca el acceso.

    Si el dispositivo no tiene sesion CONECTADA, no hace nada.
    */
    @Transactional
    public void cerrarSesionActivaPorDispositivoRevocado(Dispositivo dispositivo) {
        sesionVpnRepositorio
                .findFirstByDispositivoAndEstadoOrderByConectadoEnDesc(
                        dispositivo,
                        EstadoSesionVpn.CONECTADA
                )
                .ifPresent(sesionActiva -> {
                    sesionActiva.setEstado(EstadoSesionVpn.DESCONECTADA);
                    sesionActiva.setDesconectadoEn(LocalDateTime.now());
                    sesionActiva.setMotivoDesconexion(
                            "Dispositivo revocado por administrador"
                    );
                });
    }

    /*
     Busca usuario por nombre de usuario.
    */
    private Usuario obtenerUsuarioPorNombre(String nombreUsuario) {
        return usuarioRepositorio.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario autenticado no encontrado"
                ));
    }

    /*
     Valida que el usuario este activo.
    */
    private void validarUsuarioActivo(Usuario usuario) {
        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tu cuenta no esta activa. Contacta al administrador."
            );
        }
    }



    /*
     Obtiene el primer dispositivo aprobado del usuario.

     Por ahora el sistema permite solo un dispositivo aprobado por usuario,
     segun la regla aplicada en DispositivoServicio.
    */
    private Dispositivo obtenerDispositivoAprobado(Usuario usuario) {
        return dispositivoRepositorio.findByUsuarioOrderByRegistradoEnDesc(usuario)
                .stream()
                .filter(dispositivo -> dispositivo.getEstado() == EstadoDispositivo.APROBADO)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No tienes un dispositivo aprobado para conectar la VPN"
                ));
    }

    /*
     Valida que el dispositivo aprobado tenga una IP VPN asignada.

     En esta etapa la IP VPN se asigna cuando el admin aprueba el dispositivo.
     Ejemplo: 10.8.0.2
    */
    private void validarDispositivoTieneIpVpn(Dispositivo dispositivo) {
        if (dispositivo.getIpVpn() == null || dispositivo.getIpVpn().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tu dispositivo aprobado no tiene una IP VPN asignada"
            );
        }
    }
}