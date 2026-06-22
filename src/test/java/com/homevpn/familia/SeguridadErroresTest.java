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
class SeguridadErroresTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void debeResponderJsonCuandoNoHayToken() throws Exception {
        mockMvc.perform(get("/api/admin/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTORIZADO"))
                .andExpect(jsonPath("$.mensaje").value("No estás autenticado. Inicia sesión y envía un token válido."))
                .andExpect(jsonPath("$.estadoHttp").value(401))
                .andExpect(jsonPath("$.ruta").value("/api/admin/usuarios"))
                .andExpect(jsonPath("$.fecha").exists())
                .andExpect(jsonPath("$.detalles").isArray());
    }

    @Test
    void debeResponderJsonCuandoTokenEsInvalido() throws Exception {
        mockMvc.perform(get("/api/admin/usuarios")
                        .header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTORIZADO"))
                .andExpect(jsonPath("$.mensaje").value("Token JWT inválido o expirado"))
                .andExpect(jsonPath("$.estadoHttp").value(401))
                .andExpect(jsonPath("$.ruta").value("/api/admin/usuarios"))
                .andExpect(jsonPath("$.fecha").exists())
                .andExpect(jsonPath("$.detalles").isArray());
    }

    @Test
    void debeResponderJsonCuandoFamiliarIntentaEntrarAAdmin() throws Exception {
        String tokenAdmin = obtenerTokenUsuario("admin", "admin123");

        String nombreUsuarioFamiliar = "familiar_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        String contrasenaFamiliar = "familiar123";

        crearUsuarioFamiliar(tokenAdmin, nombreUsuarioFamiliar, contrasenaFamiliar);

        String tokenFamiliar = obtenerTokenUsuario(nombreUsuarioFamiliar, contrasenaFamiliar);

        mockMvc.perform(get("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("PROHIBIDO"))
                .andExpect(jsonPath("$.mensaje").value("No tienes permisos para acceder a este recurso."))
                .andExpect(jsonPath("$.estadoHttp").value(403))
                .andExpect(jsonPath("$.ruta").value("/api/admin/usuarios"))
                .andExpect(jsonPath("$.fecha").exists())
                .andExpect(jsonPath("$.detalles").isArray());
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
                  "nombresCompletos": "Familiar Seguridad Test",
                  "nombreUsuario": "%s",
                  "contrasena": "%s",
                  "telefono": "955555555",
                  "fechaExpiracion": null
                }
                """.formatted(nombreUsuarioFamiliar, contrasenaFamiliar);

        mockMvc.perform(post("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCrearFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuarioFamiliar))
                .andExpect(jsonPath("$.rol").value("FAMILIAR"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }
}