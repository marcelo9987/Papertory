package org.marcesoft.backend.papertory;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Los mensajes de error de la API salen en el idioma de la cabecera {@code Accept-Language}:
 * castellano, gallego o inglés; cualquier otro, o ninguno, en castellano.
 */
class IdiomaApiIntegracionTest extends ApiRestTestBase {

    @Test
    void loginIncorrectoEnCadaIdiomaYCastellanoPorDefecto() throws Exception {
        Map<String, Object> credenciales = Map.of("correo", correoAdmin, "contrasena", "no-es-esta");

        login(credenciales, "gl-ES")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Non autenticado"))
                .andExpect(jsonPath("$.detail").value("Credenciais incorrectas"));
        login(credenciales, "en-GB,en;q=0.9")
                .andExpect(jsonPath("$.title").value("Not authenticated"))
                .andExpect(jsonPath("$.detail").value("Invalid credentials"));
        login(credenciales, "fr-FR")
                .andExpect(jsonPath("$.detail").value("Credenciales inválidas"));
        login(credenciales, null)
                .andExpect(jsonPath("$.detail").value("Credenciales inválidas"));
    }

    @Test
    void argumentosSinSeparadorDeMilesYFechasComoEnLaInterfaz() throws Exception {
        conIdioma(get("/api/productos/1234567"), "en")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andExpect(jsonPath("$.detail").value("Product not found with id: 1234567"));

        // La apertura no puede ser anterior a la entrada del lote (hoy)
        long idExistencia = crearExistencia(3);
        String hoy = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        conIdioma(patch("/api/existencias/" + idExistencia + "/apertura"), "gl",
                Map.of("fechaApertura", LocalDate.now().minusDays(1).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "A data de apertura non pode ser anterior á data de entrada (" + hoy + ")"));

        conIdioma(get("/api/productos/abc"), "en")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid value for parameter \"id\": abc"));
    }

    @Test
    void validacionTraducidaConLosLimitesDeLaAnotacion() throws Exception {
        conIdioma(post("/api/usuarios"), "gl", Map.of(
                "nombre", "x".repeat(101), "correo", "non-e-un-correo", "contrasena", "curta", "rol", "OPERADOR"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos non válidos"))
                .andExpect(jsonPath("$.detail").value("A solicitude contén datos non válidos"))
                .andExpect(jsonPath("$.errores.nombre").value("O nome non pode superar os 100 caracteres"))
                .andExpect(jsonPath("$.errores.correo").value("O correo non ten un formato válido"))
                .andExpect(jsonPath("$.errores.contrasena").value("O contrasinal debe ter polo menos 8 caracteres"));

        conIdioma(post("/api/usuarios"), "en", Map.of(
                "nombre", "Larga " + sufijo, "correo", "larga-" + sufijo + "@papertory.test",
                "contrasena", "a".repeat(73), "rol", "OPERADOR"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contrasena")
                        .value(startsWith("The password is too long: at most 72 characters")));
    }

    @Test
    void erroresDeSeguridadTambienTraducidos() throws Exception {
        // 401 sin token: lo responde el filtro de seguridad, antes de Spring MVC
        mockMvc.perform(get("/api/productos").header(HttpHeaders.ACCEPT_LANGUAGE, "gl"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Non autenticado"))
                .andExpect(jsonPath("$.detail").value(startsWith("Precísase un token JWT válido")));

        // 403 de @PreAuthorize en la fachada
        String correo = "operador-idioma-" + sufijo + "@papertory.test";
        conToken(post("/api/usuarios"), tokenAdmin, Map.of(
                "nombre", "Operador " + sufijo, "correo", correo, "contrasena", CONTRASENA, "rol", "OPERADOR"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + login(correo, CONTRASENA))
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Access denied"))
                .andExpect(jsonPath("$.detail").value("You do not have permission to perform this operation"));
    }

    // ---------------------------------------------------------------- Utilidades

    private ResultActions login(Map<String, Object> credenciales, String idioma) throws Exception {
        MockHttpServletRequestBuilder peticion = post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(credenciales));
        if (idioma != null) {
            peticion.header(HttpHeaders.ACCEPT_LANGUAGE, idioma);
        }
        return mockMvc.perform(peticion);
    }

    private ResultActions conIdioma(MockHttpServletRequestBuilder peticion, String idioma) throws Exception {
        return conToken(peticion.header(HttpHeaders.ACCEPT_LANGUAGE, idioma), tokenAdmin);
    }

    private ResultActions conIdioma(MockHttpServletRequestBuilder peticion, String idioma, Object cuerpo)
            throws Exception {
        return conToken(peticion.header(HttpHeaders.ACCEPT_LANGUAGE, idioma), tokenAdmin, cuerpo);
    }
}
