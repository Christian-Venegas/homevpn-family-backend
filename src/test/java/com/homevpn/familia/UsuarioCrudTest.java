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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/*
 Test de integración para validar el CRUD administrativo de usuarios.

 Este test usa:
 - Spring Boot completo.
 - H2 en memoria.
 - Admin inicial creado por ConfiguracionInicial.
 - Login real con JWT.
 - Endpoints reales de /api/admin/usuarios.
*/
@SpringBootTest
@AutoConfigureMockMvc
class UsuarioCrudTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void adminDebeCrearObtenerActualizarSuspenderYActivarUsuarioFamiliar() throws Exception {
        String tokenAdmin = obtenerTokenAdmin();

        String nombreUsuarioUnico = "familiar_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        Long usuarioId = crearUsuarioFamiliar(tokenAdmin, nombreUsuarioUnico);

        obtenerUsuarioPorId(tokenAdmin, usuarioId, nombreUsuarioUnico);

        actualizarUsuarioFamiliar(tokenAdmin, usuarioId);

        suspenderUsuarioFamiliar(tokenAdmin, usuarioId);

        activarUsuarioFamiliar(tokenAdmin, usuarioId);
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

    private Long crearUsuarioFamiliar(String tokenAdmin, String nombreUsuarioUnico) throws Exception {
        String cuerpoCrearUsuario = """
                {
                  "nombresCompletos": "Familiar de Prueba",
                  "nombreUsuario": "%s",
                  "contrasena": "familiar123",
                  "telefono": "999999999",
                  "fechaExpiracion": null
                }
                """.formatted(nombreUsuarioUnico);

        String respuestaCrear = mockMvc.perform(post("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCrearUsuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombresCompletos").value("Familiar de Prueba"))
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuarioUnico))
                .andExpect(jsonPath("$.telefono").value("999999999"))
                .andExpect(jsonPath("$.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonCrear = objectMapper.readTree(respuestaCrear);

        return jsonCrear.get("id").asLong();
    }

    private void obtenerUsuarioPorId(
            String tokenAdmin,
            Long usuarioId,
            String nombreUsuarioEsperado
    ) throws Exception {
        mockMvc.perform(get("/api/admin/usuarios/{id}", usuarioId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioId))
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuarioEsperado))
                .andExpect(jsonPath("$.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    private void actualizarUsuarioFamiliar(String tokenAdmin, Long usuarioId) throws Exception {
        String cuerpoActualizarUsuario = """
                {
                  "nombresCompletos": "Familiar de Prueba Actualizado",
                  "telefono": "988888888",
                  "fechaExpiracion": null
                }
                """;

        mockMvc.perform(put("/api/admin/usuarios/{id}", usuarioId)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoActualizarUsuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioId))
                .andExpect(jsonPath("$.nombresCompletos").value("Familiar de Prueba Actualizado"))
                .andExpect(jsonPath("$.telefono").value("988888888"))
                .andExpect(jsonPath("$.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    private void suspenderUsuarioFamiliar(String tokenAdmin, Long usuarioId) throws Exception {
        mockMvc.perform(post("/api/admin/usuarios/{id}/suspender", usuarioId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioId))
                .andExpect(jsonPath("$.estado").value("SUSPENDIDO"));
    }

    private void activarUsuarioFamiliar(String tokenAdmin, Long usuarioId) throws Exception {
        mockMvc.perform(post("/api/admin/usuarios/{id}/activar", usuarioId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioId))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }
}