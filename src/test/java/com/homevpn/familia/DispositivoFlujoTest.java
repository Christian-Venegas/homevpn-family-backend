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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DispositivoFlujoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void debeRegistrarYAprobarDispositivo() throws Exception {
        String token = obtenerTokenAdmin();

        String appDeviceId = UUID.randomUUID().toString();

        String cuerpoRegistro = """
                {
                  "appDeviceId": "%s",
                  "nombreDispositivo": "Celular de prueba",
                  "modeloDispositivo": "Android Test",
                  "versionAndroid": "14",
                  "clavePublicaVpn": "clave-publica-temporal"
                }
                """.formatted(appDeviceId);

        String respuestaRegistro = mockMvc.perform(post("/api/usuario/dispositivos/registrar")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoRegistro))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appDeviceId").value(appDeviceId))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonRegistro = objectMapper.readTree(respuestaRegistro);
        Long dispositivoId = jsonRegistro.get("id").asLong();

        mockMvc.perform(get("/api/admin/dispositivos/pendientes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/admin/dispositivos/{id}/aprobar", dispositivoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.ipVpn").value("10.8.0." + (dispositivoId + 1)));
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
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonLogin = objectMapper.readTree(respuestaLogin);

        return jsonLogin.get("token").asText();
    }
}