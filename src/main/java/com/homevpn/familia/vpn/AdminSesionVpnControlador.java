package com.homevpn.familia.vpn;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 Endpoints administrativos para consultar sesiones VPN.
*/
@RestController
@RequestMapping("/api/admin/vpn")
public class AdminSesionVpnControlador {

    private final SesionVpnServicio sesionVpnServicio;

    public AdminSesionVpnControlador(SesionVpnServicio sesionVpnServicio) {
        this.sesionVpnServicio = sesionVpnServicio;
    }

    /*
     Lista todas las sesiones VPN de todos los usuarios.

     Ejemplo:
     GET /api/admin/vpn/sesiones
    */
    @GetMapping("/sesiones")
    public List<SesionVpnRespuesta> listarTodasSesiones() {
        return sesionVpnServicio.listarTodasSesionesAdmin();
    }
}