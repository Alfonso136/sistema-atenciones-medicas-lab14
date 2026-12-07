package pe.edu.unsch.atenciones;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AtencionesMedicasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String obtenerToken(String usuario, String contrasena) throws Exception {
        String payload = """
                {"usuario":"%s","contrasena":"%s"}
                """.formatted(usuario, contrasena);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asString();
    }

    @Test
    @DisplayName("1. Login válido genera JWT y credenciales erróneas retornan 401")
    void loginValidoEInvalido() throws Exception {
        obtenerToken("admin", "Admin123*");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuario":"admin","contrasena":"wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("2. GET /api/atenciones paginado solo accesible por ADMIN")
    void listarTodasSoloAdmin() throws Exception {
        String adminToken = obtenerToken("admin", "Admin123*");
        String medicoToken = obtenerToken("medico1", "Medico123*");
        String pacienteToken = obtenerToken("paciente1", "Paciente123*");

        mockMvc.perform(get("/api/atenciones?page=0&size=2"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/atenciones?page=0&size=2")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(3)));

        mockMvc.perform(get("/api/atenciones")
                        .header("Authorization", "Bearer " + medicoToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/atenciones")
                        .header("Authorization", "Bearer " + pacienteToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("3. GET /api/atenciones/mias solo accesible por PACIENTE y filtra sus registros")
    void listarMiasSoloPaciente() throws Exception {
        String pacienteToken = obtenerToken("paciente1", "Paciente123*");
        String adminToken = obtenerToken("admin", "Admin123*");

        mockMvc.perform(get("/api/atenciones/mias")
                        .header("Authorization", "Bearer " + pacienteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.content[*].pacienteEmail", everyItem(is("lucia.torres@correo.pe"))));

        mockMvc.perform(get("/api/atenciones/mias")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("4. Validaciones con Bean Validation rechazan campos inválidos con 400")
    void validacionCamposObligatorios() throws Exception {
        String medicoToken = obtenerToken("medico1", "Medico123*");

        mockMvc.perform(post("/api/atenciones")
                        .header("Authorization", "Bearer " + medicoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fecha":null,"motivo":"ab","pacienteId":null,"empleadoId":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.fecha", notNullValue()))
                .andExpect(jsonPath("$.detalles.motivo", notNullValue()));
    }

    @Test
    @DisplayName("5. CRUD completo: MEDICO crea y actualiza, ADMIN elimina, PACIENTE no puede crear ni eliminar")
    void flujoCrudYRoles() throws Exception {
        String medicoToken = obtenerToken("medico1", "Medico123*");
        String adminToken = obtenerToken("admin", "Admin123*");
        String pacienteToken = obtenerToken("paciente1", "Paciente123*");

        String crearJson = """
                {
                  "fecha": "2026-12-10T10:00:00",
                  "motivo": "Control cardiológico post tratamiento inicial",
                  "pacienteId": 1,
                  "empleadoId": 2,
                  "estado": "PROGRAMADA"
                }
                """;

        mockMvc.perform(post("/api/atenciones")
                        .header("Authorization", "Bearer " + pacienteToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearJson))
                .andExpect(status().isForbidden());

        MvcResult creado = mockMvc.perform(post("/api/atenciones")
                        .header("Authorization", "Bearer " + medicoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.estado", is("PROGRAMADA")))
                .andReturn();

        long id = objectMapper.readTree(creado.getResponse().getContentAsString()).get("id").asLong();

        String actualizarJson = """
                {
                  "fecha": "2026-12-10T11:30:00",
                  "motivo": "Control cardiológico completado sin observaciones",
                  "empleadoId": 2,
                  "estado": "ATENDIDA"
                }
                """;

        mockMvc.perform(put("/api/atenciones/" + id)
                        .header("Authorization", "Bearer " + medicoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(actualizarJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("ATENDIDA")));

        mockMvc.perform(delete("/api/atenciones/" + id)
                        .header("Authorization", "Bearer " + medicoToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/atenciones/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("6. Consulta personalizada @Query filtra por médico y rango de fechas")
    void consultaPersonalizadaPorMedicoYFecha() throws Exception {
        String medicoToken = obtenerToken("medico1", "Medico123*");

        mockMvc.perform(get("/api/atenciones/buscar")
                        .param("empleadoId", "2")
                        .param("fechaInicio", "2026-12-01T00:00:00")
                        .param("fechaFin", "2026-12-31T23:59:59")
                        .header("Authorization", "Bearer " + medicoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[*].empleadoId", everyItem(is(2))));
    }
}
