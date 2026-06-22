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
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/*
 Test de integracion para validar la VPN simulada.

 Este test representa el flujo que usara la app Android:
 - Usuario familiar con dispositivo aprobado presiona "Conectar VPN".
 - Backend crea una sesion simulada CONECTADA.
 - Luego el usuario puede desconectar.
*/
@SpringBootTest
@AutoConfigureMockMvc
class SesionVpnControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void familiarConDispositivoAprobadoDebeConectarYDesconectarVpnSimulada() throws Exception {
        String tokenAdmin = obtenerTokenUsuario("admin", "admin123");

        String nombreUsuarioFamiliar = generarNombreUsuarioUnico();
        String contrasenaFamiliar = "familiar123";

        crearUsuarioFamiliar(tokenAdmin, nombreUsuarioFamiliar, contrasenaFamiliar);

        String tokenFamiliar = obtenerTokenUsuario(nombreUsuarioFamiliar, contrasenaFamiliar);

        String appDeviceId = generarAppDeviceId();

        Long dispositivoId = registrarDispositivoFamiliar(tokenFamiliar, appDeviceId);

        aprobarDispositivo(tokenAdmin, dispositivoId);

        Long sesionId = conectarVpn(tokenFamiliar, appDeviceId);

        consultarSesionActualConectada(tokenFamiliar, sesionId, appDeviceId);

        desconectarVpn(tokenFamiliar, sesionId);

        consultarSesionActualSinContenido(tokenFamiliar);

        listarHistorialSesiones(tokenFamiliar, sesionId);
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
                  "nombresCompletos": "Familiar VPN Test",
                  "nombreUsuario": "%s",
                  "contrasena": "%s",
                  "telefono": "922222222",
                  "fechaExpiracion": null
                }
                """.formatted(nombreUsuarioFamiliar, contrasenaFamiliar);

        mockMvc.perform(post("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCrearFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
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
                  "nombreDispositivo": "Celular VPN Test",
                  "modeloDispositivo": "Android Test",
                  "versionAndroid": "14",
                  "clavePublicaVpn": "clave-publica-temporal-vpn-test"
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

    private Long conectarVpn(
            String tokenFamiliar,
            String appDeviceId
    ) throws Exception {
        String respuestaConexion = mockMvc.perform(post("/api/usuario/vpn/conectar")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombreUsuario").exists())
                .andExpect(jsonPath("$.appDeviceId").value(appDeviceId))
                .andExpect(jsonPath("$.estado").value("CONECTADA"))
                .andExpect(jsonPath("$.ipVpn", not(blankOrNullString())))
                .andExpect(jsonPath("$.conectadoEn").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonConexion = objectMapper.readTree(respuestaConexion);

        return jsonConexion.get("id").asLong();
    }

    private void consultarSesionActualConectada(
            String tokenFamiliar,
            Long sesionId,
            String appDeviceId
    ) throws Exception {
        mockMvc.perform(get("/api/usuario/vpn/sesion-actual")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sesionId))
                .andExpect(jsonPath("$.appDeviceId").value(appDeviceId))
                .andExpect(jsonPath("$.estado").value("CONECTADA"))
                .andExpect(jsonPath("$.ipVpn", not(blankOrNullString())));
    }

    private void desconectarVpn(
            String tokenFamiliar,
            Long sesionId
    ) throws Exception {
        mockMvc.perform(post("/api/usuario/vpn/desconectar")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sesionId))
                .andExpect(jsonPath("$.estado").value("DESCONECTADA"))
                .andExpect(jsonPath("$.desconectadoEn").exists())
                .andExpect(jsonPath("$.motivoDesconexion").value("Desconexion solicitada por el usuario"));
    }

    private void consultarSesionActualSinContenido(String tokenFamiliar) throws Exception {
        mockMvc.perform(get("/api/usuario/vpn/sesion-actual")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isNoContent());
    }

    private void listarHistorialSesiones(
            String tokenFamiliar,
            Long sesionId
    ) throws Exception {
        mockMvc.perform(get("/api/usuario/vpn/mis-sesiones")
                        .header("Authorization", "Bearer " + tokenFamiliar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(sesionId))
                .andExpect(jsonPath("$[0].estado").value("DESCONECTADA"))
                .andExpect(jsonPath("$[0].desconectadoEn").exists());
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