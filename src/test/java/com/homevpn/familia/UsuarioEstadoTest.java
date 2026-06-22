package com.homevpn.familia;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/*
 Test de integración para validar el endpoint:

 GET /api/usuario/estado

 Este endpoint será usado por la app Android para saber:
 - quién es el usuario autenticado
 - si la cuenta está activa
 - si tiene dispositivos registrados
 - si tiene dispositivo aprobado
 - si puede conectar la VPN
*/
@SpringBootTest
@AutoConfigureMockMvc
class UsuarioEstadoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void familiarSinDispositivoAprobadoNoDebePoderConectarVpn() throws Exception {
        String tokenAdmin = obtenerTokenAdmin();

        String nombreUsuarioFamiliar = generarNombreUsuarioUnico();
        String contrasenaFamiliar = "familiar123";

        crearUsuarioFamiliar(tokenAdmin, nombreUsuarioFamiliar, contrasenaFamiliar);

        String tokenFamiliar = obtenerTokenUsuario(nombreUsuarioFamiliar, contrasenaFamiliar);

        mockMvc.perform(get("/api/usuario/estado")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.nombreUsuario").value(nombreUsuarioFamiliar))
                .andExpect(jsonPath("$.usuario.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.usuario.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.dispositivos").isArray())
                .andExpect(jsonPath("$.dispositivos").isEmpty())
                .andExpect(jsonPath("$.tieneDispositivoAprobado").value(false))
                .andExpect(jsonPath("$.puedeRegistrarDispositivo").value(true))
                .andExpect(jsonPath("$.puedeConectarVpn").value(false))
                .andExpect(jsonPath("$.mensaje").value(
                        "Tu cuenta está activa, pero todavía no registraste ningún dispositivo."
                ));
    }

    @Test
    void familiarConDispositivoAprobadoDebePoderConectarVpn() throws Exception {
        String tokenAdmin = obtenerTokenAdmin();

        String nombreUsuarioFamiliar = generarNombreUsuarioUnico();
        String contrasenaFamiliar = "familiar123";

        crearUsuarioFamiliar(tokenAdmin, nombreUsuarioFamiliar, contrasenaFamiliar);

        String tokenFamiliar = obtenerTokenUsuario(nombreUsuarioFamiliar, contrasenaFamiliar);

        String appDeviceId = generarAppDeviceId();

        Long dispositivoId = registrarDispositivoFamiliar(tokenFamiliar, appDeviceId);

        aprobarDispositivo(tokenAdmin, dispositivoId);

        mockMvc.perform(get("/api/usuario/estado")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.nombreUsuario").value(nombreUsuarioFamiliar))
                .andExpect(jsonPath("$.usuario.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.usuario.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.dispositivos").isArray())
                .andExpect(jsonPath("$.dispositivos[0].appDeviceId").value(appDeviceId))
                .andExpect(jsonPath("$.dispositivos[0].estado").value("APROBADO"))
                .andExpect(jsonPath("$.dispositivos[0].ipVpn", not(blankOrNullString())))
                .andExpect(jsonPath("$.tieneDispositivoAprobado").value(true))
                .andExpect(jsonPath("$.puedeRegistrarDispositivo").value(false))
                .andExpect(jsonPath("$.puedeConectarVpn").value(true))
                .andExpect(jsonPath("$.mensaje").value(
                        "Tu cuenta y dispositivo están listos para conectar la VPN."
                ));
    }

    private String obtenerTokenAdmin() throws Exception {
        return obtenerTokenUsuario("admin", "admin123");
    }

    private String obtenerTokenUsuario(
            String nombreUsuario,
            String contrasena
    ) throws Exception {
        String cuerpoLogin = """
                {
                  "nombreUsuario": "%s",
                  "contrasena": "%s"
                }
                """.formatted(nombreUsuario, contrasena);

        String respuestaLogin = mockMvc.perform(post("/api/autenticacion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tipoToken").value("Bearer"))
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuario))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonLogin = objectMapper.readTree(respuestaLogin);

        return jsonLogin.get("token").asText();
    }

    private void crearUsuarioFamiliar(
            String tokenAdmin,
            String nombreUsuarioFamiliar,
            String contrasenaFamiliar
    ) throws Exception {
        String cuerpoCrearFamiliar = """
                {
                  "nombresCompletos": "Familiar Estado Test",
                  "nombreUsuario": "%s",
                  "contrasena": "%s",
                  "telefono": "911111111",
                  "fechaExpiracion": null
                }
                """.formatted(nombreUsuarioFamiliar, contrasenaFamiliar);

        mockMvc.perform(post("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCrearFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombresCompletos").value("Familiar Estado Test"))
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuarioFamiliar))
                .andExpect(jsonPath("$.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    private Long registrarDispositivoFamiliar(
            String tokenFamiliar,
            String appDeviceId
    ) throws Exception {
        String cuerpoRegistrarDispositivo = """
                {
                  "appDeviceId": "%s",
                  "nombreDispositivo": "Celular Estado Test",
                  "modeloDispositivo": "Android Test",
                  "versionAndroid": "14",
                  "clavePublicaVpn": "clave-publica-temporal-estado-test"
                }
                """.formatted(appDeviceId);

        String respuestaRegistro = mockMvc.perform(post("/api/usuario/dispositivos/registrar")
                        .header("Authorization", "Bearer " + tokenFamiliar)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoRegistrarDispositivo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.appDeviceId").value(appDeviceId))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.ipVpn").isEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonRegistro = objectMapper.readTree(respuestaRegistro);

        return jsonRegistro.get("id").asLong();
    }

    private void aprobarDispositivo(
            String tokenAdmin,
            Long dispositivoId
    ) throws Exception {
        mockMvc.perform(post("/api/admin/dispositivos/{id}/aprobar", dispositivoId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dispositivoId))
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.ipVpn", not(blankOrNullString())));
    }

    private String generarNombreUsuarioUnico() {
        return "familiar_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);
    }

    private String generarAppDeviceId() {
        return "device_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);
    }
}