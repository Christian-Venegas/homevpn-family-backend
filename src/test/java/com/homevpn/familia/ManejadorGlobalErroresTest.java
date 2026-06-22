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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ManejadorGlobalErroresTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void debeResponderJsonCuandoFaltaCampoObligatorio() throws Exception {
        String tokenAdmin = obtenerTokenAdmin();

        String cuerpoSinContrasena = """
                {
                  "nombresCompletos": "Usuario Error Test",
                  "nombreUsuario": "usuario_error_test",
                  "telefono": "933333333"
                }
                """;

        mockMvc.perform(post("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoSinContrasena))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").value("La solicitud contiene datos inválidos"))
                .andExpect(jsonPath("$.estadoHttp").value(400))
                .andExpect(jsonPath("$.ruta").value("/api/admin/usuarios"))
                .andExpect(jsonPath("$.fecha").exists())
                .andExpect(jsonPath("$.detalles").isArray())
                .andExpect(content().string(containsString("contrasena")));
    }

    @Test
    void debeResponderJsonCuandoUsuarioYaExiste() throws Exception {
        String tokenAdmin = obtenerTokenAdmin();

        String nombreUsuarioUnico = "duplicado_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        crearUsuarioFamiliar(tokenAdmin, nombreUsuarioUnico);

        String cuerpoDuplicado = """
                {
                  "nombresCompletos": "Usuario Duplicado Test",
                  "nombreUsuario": "%s",
                  "contrasena": "duplicado123",
                  "telefono": "944444444"
                }
                """.formatted(nombreUsuarioUnico);

        mockMvc.perform(post("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoDuplicado))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLICTO"))
                .andExpect(jsonPath("$.estadoHttp").value(409))
                .andExpect(jsonPath("$.ruta").value("/api/admin/usuarios"))
                .andExpect(jsonPath("$.fecha").exists())
                .andExpect(jsonPath("$.mensaje").value("Ya existe un usuario con ese nombre de usuario"));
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
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonLogin = objectMapper.readTree(respuestaLogin);

        return jsonLogin.get("token").asText();
    }

    private void crearUsuarioFamiliar(
            String tokenAdmin,
            String nombreUsuario
    ) throws Exception {
        String cuerpoCrearUsuario = """
                {
                  "nombresCompletos": "Usuario Duplicado Base",
                  "nombreUsuario": "%s",
                  "contrasena": "duplicado123",
                  "telefono": "944444444"
                }
                """.formatted(nombreUsuario);

        mockMvc.perform(post("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCrearUsuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuario));
    }
}