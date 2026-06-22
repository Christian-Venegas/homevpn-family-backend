package com.homevpn.familia.dispositivo;

/*
 Estados posibles de un dispositivo registrado.

 PENDIENTE:
 El dispositivo fue registrado por el usuario, pero todavía espera aprobación del administrador.

 APROBADO:
 El administrador aprobó el dispositivo. Puede usar la VPN cuando implementemos el túnel real.

 RECHAZADO:
 El administrador rechazó la solicitud inicial.

 REVOCADO:
 El dispositivo antes podía usarse, pero el administrador le quitó el acceso.
*/
public enum EstadoDispositivo {
    PENDIENTE,
    APROBADO,
    RECHAZADO,
    REVOCADO,
    DESVINCULADO
}