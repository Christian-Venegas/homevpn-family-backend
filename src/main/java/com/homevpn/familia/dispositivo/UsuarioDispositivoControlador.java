package com.homevpn.familia.dispositivo;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 Endpoints para usuarios autenticados.

 Estos endpoints serán usados por la app Android del familiar.
 El usuario debe enviar un token JWT válido.
*/
@RestController
@RequestMapping("/api/usuario/dispositivos")
public class UsuarioDispositivoControlador {

    private final DispositivoServicio dispositivoServicio;

    public UsuarioDispositivoControlador(DispositivoServicio dispositivoServicio) {
        this.dispositivoServicio = dispositivoServicio;
    }

    /*
     Registra el dispositivo del usuario autenticado.

     Ejemplo:
     POST /api/usuario/dispositivos/registrar

     El usuario autenticado se obtiene desde el token JWT mediante Authentication.
    */
    @PostMapping("/registrar")
    public DispositivoRespuesta registrarDispositivo(
            Authentication authentication,
            @Valid @RequestBody DispositivoRegistroSolicitud solicitud
    ) {
        return dispositivoServicio.registrarDispositivo(
                authentication.getName(),
                solicitud
        );
    }

    /*
     Lista los dispositivos registrados del usuario autenticado.

     Ejemplo:
     GET /api/usuario/dispositivos/mis-dispositivos
    */
    @GetMapping("/mis-dispositivos")
    public List<DispositivoRespuesta> listarMisDispositivos(Authentication authentication) {
        return dispositivoServicio.listarMisDispositivos(authentication.getName());
    }
}
