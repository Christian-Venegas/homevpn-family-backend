# HomeVPN Family Backend

Backend REST desarrollado con Java 21, Spring Boot y PostgreSQL para gestionar usuarios, dispositivos y sesiones de acceso seguro a una red privada.

## Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring Security
- JWT
- PostgreSQL
- JPA / Hibernate
- Maven
- REST API

## Funcionalidades principales

- Login con JWT.
- Control de roles: administrador y usuario autorizado.
- Gestión de usuarios autorizados.
- Creación de usuarios.
- Renovación de acceso.
- Suspensión y bloqueo de usuarios.
- Restablecimiento de contraseña.
- Registro de dispositivos.
- Aprobación de dispositivos pendientes.
- Rechazo de solicitudes de dispositivos.
- Revocación de dispositivos.
- Reactivación de dispositivos.
- Desvinculación de dispositivos.
- Consulta de estado de usuario.
- Control de sesiones de red.
- Historial de sesiones.

## Estados principales

### Usuarios

- ACTIVO
- SUSPENDIDO
- BLOQUEADO

### Dispositivos

- PENDIENTE
- APROBADO
- RECHAZADO
- REVOCADO
- DESVINCULADO

### Sesiones

- CONECTADA
- DESCONECTADA

## Objetivo del proyecto

HomeVPN Family Backend fue desarrollado como un sistema de control de acceso seguro para usuarios y dispositivos autorizados. El proyecto permite administrar accesos, validar dispositivos, controlar estados de conexión y gestionar escenarios reales como cambio de celular, dispositivo robado, acceso revocado o solicitud pendiente de aprobación.

## Aprendizajes

Este proyecto fortaleció conocimientos en:

- Arquitectura cliente-servidor.
- Diseño de APIs REST.
- Seguridad con JWT.
- Spring Security.
- Persistencia con PostgreSQL.
- Modelado de estados de negocio.
- Manejo de errores HTTP.
- Integración con aplicación Android.
- Depuración de flujos reales de autenticación y dispositivos.

## Estado del proyecto

Proyecto funcional en versión inicial para portafolio profesional.