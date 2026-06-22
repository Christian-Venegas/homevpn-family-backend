package com.homevpn.familia.usuario;

/*
 Roles principales del sistema.

 ADMIN:
 Puede administrar usuarios, dispositivos, sesiones VPN y permisos.

 FAMILIAR:
 Puede iniciar sesión, registrar su dispositivo y conectarse a la VPN si está aprobado.
*/
public enum RolUsuario {
    ADMIN,
    FAMILIAR
}