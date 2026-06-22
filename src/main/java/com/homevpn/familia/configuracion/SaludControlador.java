package com.homevpn.familia.configuracion;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


/*
 Controlador simple para verificar que el backend está encendido.
*/


@RestController
public class SaludControlador {

    @GetMapping("/api/salud")
    public String verificarSalud() {
        return "HomeVPN Familia backend funcionando correctamente";
    }
}