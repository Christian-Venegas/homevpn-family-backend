package com.homevpn.familia.vpn;

/*
 Estados posibles de una sesion VPN.

 CONECTADA:
 La sesion esta activa. En esta etapa sera simulada.

 DESCONECTADA:
 La sesion fue cerrada correctamente.

 FALLIDA:
 Hubo un intento de conexion, pero no se pudo completar.

 EXPIRADA:
 La sesion termino por tiempo, regla o limpieza automatica futura.
*/
public enum EstadoSesionVpn {
    CONECTADA,
    DESCONECTADA,
    FALLIDA,
    EXPIRADA
}