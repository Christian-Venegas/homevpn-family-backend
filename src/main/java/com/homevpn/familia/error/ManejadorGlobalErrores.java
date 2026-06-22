package com.homevpn.familia.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/*
 Manejador global de errores.

 Esta clase intercepta excepciones comunes y las transforma en respuestas JSON limpias.
 Esto ayuda a que la app Android reciba errores entendibles y consistentes.
*/
@RestControllerAdvice
public class ManejadorGlobalErrores {

    /*
     Maneja errores lanzados manualmente con ResponseStatusException.

     Ejemplos:
     - Usuario no encontrado
     - Dispositivo no aprobado
     - Usuario ya existe
     - No tienes sesión VPN activa
    */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorRespuesta> manejarResponseStatusException(
            ResponseStatusException excepcion,
            HttpServletRequest solicitud
    ) {
        HttpStatusCode statusCode = excepcion.getStatusCode();
        int estadoHttp = statusCode.value();

        String mensaje = excepcion.getReason();

        if (mensaje == null || mensaje.isBlank()) {
            mensaje = "Ocurrió un error procesando la solicitud";
        }

        ErrorRespuesta error = construirError(
                codigoPorEstadoHttp(estadoHttp),
                mensaje,
                estadoHttp,
                solicitud.getRequestURI(),
                List.of(mensaje)
        );

        return ResponseEntity.status(statusCode).body(error);
    }

    /*
     Maneja errores de validación de @Valid.

     Ejemplo:
     Si falta contrasena en CrearUsuarioSolicitud,
     se devuelve un JSON con detalles por campo.
    */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> manejarErroresValidacion(
            MethodArgumentNotValidException excepcion,
            HttpServletRequest solicitud
    ) {
        List<String> detalles = excepcion.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatearErrorCampo)
                .toList();

        ErrorRespuesta error = construirError(
                "SOLICITUD_INVALIDA",
                "La solicitud contiene datos inválidos",
                HttpStatus.BAD_REQUEST.value(),
                solicitud.getRequestURI(),
                detalles
        );

        return ResponseEntity.badRequest().body(error);
    }

    /*
     Maneja errores de validación en parámetros o restricciones.
    */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorRespuesta> manejarConstraintViolationException(
            ConstraintViolationException excepcion,
            HttpServletRequest solicitud
    ) {
        List<String> detalles = excepcion.getConstraintViolations()
                .stream()
                .map(violacion -> violacion.getPropertyPath() + ": " + violacion.getMessage())
                .toList();

        ErrorRespuesta error = construirError(
                "SOLICITUD_INVALIDA",
                "La solicitud contiene parámetros inválidos",
                HttpStatus.BAD_REQUEST.value(),
                solicitud.getRequestURI(),
                detalles
        );

        return ResponseEntity.badRequest().body(error);
    }

    /*
     Maneja errores de integridad de base de datos.

     Ejemplo:
     - Nombre de usuario duplicado
     - AppDeviceId duplicado
     - Relación inválida
    */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorRespuesta> manejarDataIntegrityViolationException(
            DataIntegrityViolationException excepcion,
            HttpServletRequest solicitud
    ) {
        ErrorRespuesta error = construirError(
                "CONFLICTO_DATOS",
                "La operación no se pudo completar por conflicto de datos",
                HttpStatus.CONFLICT.value(),
                solicitud.getRequestURI(),
                List.of("Verifica que no estés registrando datos duplicados o inválidos")
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /*
     Maneja cualquier error inesperado.

     Importante:
     No devolvemos el stacktrace al cliente por seguridad.
    */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespuesta> manejarErrorGeneral(
            Exception excepcion,
            HttpServletRequest solicitud
    ) {
        ErrorRespuesta error = construirError(
                "ERROR_INTERNO",
                "Ocurrió un error inesperado en el servidor",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                solicitud.getRequestURI(),
                List.of("Contacta al administrador si el problema continúa")
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    private ErrorRespuesta construirError(
            String codigo,
            String mensaje,
            int estadoHttp,
            String ruta,
            List<String> detalles
    ) {
        return new ErrorRespuesta(
                codigo,
                mensaje,
                estadoHttp,
                ruta,
                LocalDateTime.now(),
                detalles
        );
    }

    private String formatearErrorCampo(FieldError errorCampo) {
        return errorCampo.getField() + ": " + errorCampo.getDefaultMessage();
    }

    private String codigoPorEstadoHttp(int estadoHttp) {
        return switch (estadoHttp) {
            case 400 -> "SOLICITUD_INVALIDA";
            case 401 -> "NO_AUTORIZADO";
            case 403 -> "PROHIBIDO";
            case 404 -> "NO_ENCONTRADO";
            case 409 -> "CONFLICTO";
            default -> "ERROR";
        };
    }
}