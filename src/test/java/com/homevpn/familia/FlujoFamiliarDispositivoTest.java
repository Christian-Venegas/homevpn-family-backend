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

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FlujoFamiliarDispositivoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void debeCompletarFlujoFamiliarRegistroYAprobacionDeDispositivo() throws Exception {
        String tokenAdmin = obtenerTokenAdmin();

        String nombreUsuarioFamiliar = generarNombreUsuarioUnico();
        String contrasenaFamiliar = "familiar123";

        crearUsuarioFamiliar(tokenAdmin, nombreUsuarioFamiliar, contrasenaFamiliar);

        String tokenFamiliar = obtenerTokenFamiliar(nombreUsuarioFamiliar, contrasenaFamiliar);

        String appDeviceId = "dispositivo-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);

        Long dispositivoId = registrarDispositivoDelFamiliar(tokenFamiliar, appDeviceId);

        verificarDispositivoApareceComoPendiente(tokenAdmin, appDeviceId);

        aprobarDispositivoComoAdmin(tokenAdmin, dispositivoId);

        verificarDispositivoAprobadoDesdeCuentaFamiliar(tokenFamiliar, appDeviceId);
    }

    private String obtenerTokenAdmin() throws Exception {
        String cuerpoLogin = """
                {
                  "nombreUsuario": "admin",
                  "contrasena": "admin123"
                }
                """;

        String respuestaLogin = mockMvc.perform(post("/api/autenticacion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tipoToken").value("Bearer"))
                .andExpect(jsonPath("$.nombreUsuario").value("admin"))
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonLogin = objectMapper.readTree(respuestaLogin);

        return jsonLogin.get("token").asText();
    }

    private String obtenerTokenFamiliar(
            String nombreUsuarioFamiliar,
            String contrasenaFamiliar
    ) throws Exception {
        String cuerpoLogin = """
                {
                  "nombreUsuario": "%s",
                  "contrasena": "%s"
                }
                """.formatted(nombreUsuarioFamiliar, contrasenaFamiliar);

        String respuestaLogin = mockMvc.perform(post("/api/autenticacion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tipoToken").value("Bearer"))
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuarioFamiliar))
                .andExpect(jsonPath("$.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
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
                  "nombresCompletos": "Familiar Flujo Test",
                  "nombreUsuario": "%s",
                  "contrasena": "%s",
                  "telefono": "900000000",
                  "fechaExpiracion": null
                }
                """.formatted(nombreUsuarioFamiliar, contrasenaFamiliar);

        mockMvc.perform(post("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCrearFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombresCompletos").value("Familiar Flujo Test"))
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuarioFamiliar))
                .andExpect(jsonPath("$.telefono").value("900000000"))
                .andExpect(jsonPath("$.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    private Long registrarDispositivoDelFamiliar(
            String tokenFamiliar,
            String appDeviceId
    ) throws Exception {
        String cuerpoRegistrarDispositivo = """
                {
                  "appDeviceId": "%s",
                  "nombreDispositivo": "Celular Familiar Test",
                  "modeloDispositivo": "Android Test",
                  "versionAndroid": "14",
                  "clavePublicaVpn": "clave-publica-temporal-familiar"
                }
                """.formatted(appDeviceId);

        String respuestaRegistro = mockMvc.perform(post("/api/usuario/dispositivos/registrar")
                        .header("Authorization", "Bearer " + tokenFamiliar)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoRegistrarDispositivo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.appDeviceId").value(appDeviceId))
                .andExpect(jsonPath("$.nombreUsuario").exists())
                .andExpect(jsonPath("$.nombreDispositivo").value("Celular Familiar Test"))
                .andExpect(jsonPath("$.modeloDispositivo").value("Android Test"))
                .andExpect(jsonPath("$.versionAndroid").value("14"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.ipVpn").isEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonRegistro = objectMapper.readTree(respuestaRegistro);

        return jsonRegistro.get("id").asLong();
    }

    private void verificarDispositivoApareceComoPendiente(
            String tokenAdmin,
            String appDeviceId
    ) throws Exception {
        mockMvc.perform(get("/api/admin/dispositivos/pendientes")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(appDeviceId)))
                .andExpect(content().string(containsString("PENDIENTE")));
    }

    private void aprobarDispositivoComoAdmin(
            String tokenAdmin,
            Long dispositivoId
    ) throws Exception {
        mockMvc.perform(post("/api/admin/dispositivos/{id}/aprobar", dispositivoId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dispositivoId))
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.ipVpn").exists());
    }

    private void verificarDispositivoAprobadoDesdeCuentaFamiliar(
            String tokenFamiliar,
            String appDeviceId
    ) throws Exception {
        mockMvc.perform(get("/api/usuario/dispositivos/mis-dispositivos")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].appDeviceId").value(appDeviceId))
                .andExpect(jsonPath("$[0].estado").value("APROBADO"))
                .andExpect(jsonPath("$[0].ipVpn").exists());
    }

    private String generarNombreUsuarioUnico() {
        return "familiar_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);
    }
}