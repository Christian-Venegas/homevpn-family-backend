package com.homevpn.familia.dispositivo;

import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 Endpoints administrativos para revisar, aprobar, rechazar o revocar dispositivos.

 Estos endpoints solo deben ser usados por usuarios con rol ADMIN.
 La protección ya viene desde ConfiguracionSeguridad con /api/admin/**.
*/
@RestController
@RequestMapping("/api/admin/dispositivos")
public class AdminDispositivoControlador {

    private final DispositivoServicio dispositivoServicio;

    public AdminDispositivoControlador(DispositivoServicio dispositivoServicio) {
        this.dispositivoServicio = dispositivoServicio;
    }

    /*
     Lista todos los dispositivos registrados.

     Ejemplo:
     GET /api/admin/dispositivos
    */
    @GetMapping
    public List<DispositivoRespuesta> listarTodos() {
        return dispositivoServicio.listarTodos();
    }

    /*
     Lista solo dispositivos pendientes de aprobación.

     Ejemplo:
     GET /api/admin/dispositivos/pendientes
    */
    @GetMapping("/pendientes")
    public List<DispositivoRespuesta> listarPendientes() {
        return dispositivoServicio.listarPendientes();
    }

    /*
     Aprueba un dispositivo pendiente.

     Ejemplo:
     POST /api/admin/dispositivos/1/aprobar
    */
    @PostMapping("/{id}/aprobar")
    public DispositivoRespuesta aprobarDispositivo(@PathVariable Long id) {
        return dispositivoServicio.aprobarDispositivo(id);
    }

    /*
     Rechaza un dispositivo pendiente.

     Ejemplo:
     POST /api/admin/dispositivos/1/rechazar
    */
    @PostMapping("/{id}/rechazar")
    public DispositivoRespuesta rechazarDispositivo(@PathVariable Long id) {
        return dispositivoServicio.rechazarDispositivo(id);
    }

    /*
     Revoca un dispositivo aprobado o registrado.

     Ejemplo:
     POST /api/admin/dispositivos/1/revocar
    */
    @PostMapping("/{id}/revocar")
    public DispositivoRespuesta revocarDispositivo(@PathVariable Long id) {
        return dispositivoServicio.revocarDispositivo(id);
    }

    /*
 Reactiva un dispositivo revocado.

 Ejemplo:
 POST /api/admin/dispositivos/1/reactivar
*/
    @PostMapping("/{id}/reactivar")
    public DispositivoRespuesta reactivarDispositivo(@PathVariable Long id) {
        return dispositivoServicio.reactivarDispositivo(id);
    }

    @PutMapping("/{id}/desvincular")
    public DispositivoRespuesta desvincularDispositivo(
            @PathVariable Long id
    ) {
        return dispositivoServicio.desvincularDispositivo(id);
    }

}