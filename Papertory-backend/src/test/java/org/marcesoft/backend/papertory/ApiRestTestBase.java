package org.marcesoft.backend.papertory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.marcesoft.backend.papertory.dao.UsuarioDAO;
import org.marcesoft.backend.papertory.modelo.Usuario;
import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base de las pruebas de la API REST contra {@code papertory_test}: crea un administrador con sufijo
 * único antes de cada prueba y ofrece utilidades para autenticarse y crear datos por HTTP.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiRestTestBase {

    protected static final String CONTRASENA = "contrasena-segura";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TransactionTemplate transactionTemplate;

    protected String sufijo;
    protected String correoAdmin;
    protected String tokenAdmin;

    @BeforeEach
    void prepararAdministrador() throws Exception {
        sufijo = UUID.randomUUID().toString().substring(0, 8);
        correoAdmin = "admin-api-" + sufijo + "@papertory.test";
        transactionTemplate.executeWithoutResult(estado -> usuarioDAO.guardar(new Usuario(
                "Admin API " + sufijo, correoAdmin, passwordEncoder.encode(CONTRASENA), RolUsuario.ADMIN)));
        tokenAdmin = login(correoAdmin, CONTRASENA);
    }

    // ---------------------------------------------------------------- Utilidades

    protected long crearExistencia(int cantidad) throws Exception {
        long idProveedor = idDe(conToken(post("/api/proveedores"), tokenAdmin, proveedor()));
        long idLocalizacion = idDe(conToken(post("/api/localizaciones"), tokenAdmin, Map.of(
                "nombre", "Almacén " + sufijo, "descripcion", "Estantería B")));
        long idProducto = idDe(conToken(post("/api/productos/merchandising"), tokenAdmin, Map.of(
                "nombre", "Camiseta " + sufijo,
                "descripcion", "Camiseta de algodón",
                "codigo", "CAM-" + sufijo,
                "talla", "M",
                "color", "VERDE",
                "precio", "15.00",
                "iva", "21")));
        return idDe(conToken(post("/api/existencias"), tokenAdmin, Map.of(
                "idProducto", idProducto,
                "idLocalizacion", idLocalizacion,
                "idProveedor", idProveedor,
                "cantidadInicial", cantidad)));
    }

    protected Map<String, Object> proveedor() {
        return Map.of(
                "nombre", "Imprenta " + sufijo,
                "email", "imprenta-" + sufijo + "@papertory.test",
                "telefono", "+34 600 000 000",
                "direccion", "Rúa Exemplo 1",
                "pais", "España",
                "vatid", "ES" + sufijo);
    }

    protected Map<String, Object> materialPromocional(String codigo) {
        return Map.of(
                "nombre", "Póster " + sufijo,
                "descripcion", "Póster A2",
                "codigo", codigo,
                "tipo", "poster",
                "ancho", "420",
                "alto", "594");
    }

    protected String login(String correo, String contrasena) throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", correo, "contrasena", contrasena))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(respuesta).get("token").asText();
    }

    protected ResultActions conToken(MockHttpServletRequestBuilder peticion, String token) throws Exception {
        return mockMvc.perform(peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    protected ResultActions conToken(MockHttpServletRequestBuilder peticion, String token, Object cuerpo)
            throws Exception {
        return conToken(peticion.contentType(MediaType.APPLICATION_JSON).content(json(cuerpo)), token);
    }

    /**
     * Devuelve el identificador del recurso creado (primer campo {@code id*} de la respuesta).
     */
    protected long idDe(ResultActions resultado) throws Exception {
        JsonNode nodo = objectMapper.readTree(resultado.andReturn().getResponse().getContentAsString());
        var campos = nodo.fieldNames();
        while (campos.hasNext()) {
            String campo = campos.next();
            if (campo.startsWith("id")) {
                return nodo.get(campo).asLong();
            }
        }
        throw new IllegalStateException("La respuesta no contiene un identificador: " + nodo);
    }

    protected String json(Object valor) throws Exception {
        return objectMapper.writeValueAsString(valor);
    }
}
