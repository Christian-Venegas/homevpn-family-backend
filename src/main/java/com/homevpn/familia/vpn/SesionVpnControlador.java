package com.homevpn.familia.vpn;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 Controlador para manejar sesiones VPN simuladas.

 Estos endpoints seran usados por la app Android:
 - conectar VPN
 - desconectar VPN
 - consultar sesion actual
 - listar historial de sesiones

 Nota:
 Por ahora la VPN es simulada.
 Mas adelante este controlador seguira igual, pero SesionVpnServicio llamara
 a la logica real de WireGuard.
*/
@RestController
@RequestMapping("/api/usuario/vpn")
public class SesionVpnControlador {

    private final SesionVpnServicio sesionVpnServicio;

    public SesionVpnControlador(SesionVpnServicio sesionVpnServicio) {
        this.sesionVpnServicio = sesionVpnServicio;
    }

    /*
     Conecta una sesion VPN simulada.

     Requiere:
     - Usuario autenticado con JWT.
     - Usuario ACTIVO.
     - Dispositivo APROBADO.
     - Dispositivo con ipVpn asignada.

     Ejemplo:
     POST /api/usuario/vpn/conectar
    */
    @PostMapping("/conectar")
    public SesionVpnRespuesta conectarVpn(Authentication authentication) {
        return sesionVpnServicio.conectarVpn(authentication.getName());
    }

    /*
     Desconecta la sesion VPN activa del usuario autenticado.

     Ejemplo:
     POST /api/usuario/vpn/desconectar
    */
    @PostMapping("/desconectar")
    public SesionVpnRespuesta desconectarVpn(Authentication authentication) {
        return sesionVpnServicio.desconectarVpn(authentication.getName());
    }

    /*
     Consulta la sesion VPN actualmente conectada.

     Si existe sesion conectada:
     - Devuelve 200 OK con la sesion.

     Si no existe sesion conectada:
     - Devuelve 204 No Content.

     Ejemplo:
     GET /api/usuario/vpn/sesion-actual
    */
    @GetMapping("/sesion-actual")
    public ResponseEntity<SesionVpnRespuesta> obtenerSesionActual(Authentication authentication) {
        return sesionVpnServicio.obtenerSesionActual(authentication.getName())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /*
     Lista el historial de sesiones VPN del usuario autenticado.

     Ejemplo:
     GET /api/usuario/vpn/mis-sesiones
    */
    @GetMapping("/mis-sesiones")
    public List<SesionVpnRespuesta> listarMisSesiones(Authentication authentication) {
        return sesionVpnServicio.listarMisSesiones(authentication.getName());
    }
}