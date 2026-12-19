package org.marcesoft.backend.papertory;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas extremo a extremo de la API REST: JWT real, RBAC, validación y códigos HTTP,
 * contra la base de datos {@code papertory_test}.
 */
class ApiRestIntegracionTest extends ApiRestTestBase {

    // ---------------------------------------------------------------- Autenticación y seguridad

    @Test
    void loginCorrectoDevuelveTokenYCredencialesIncorrectasDevuelven401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", correoAdmin, "contrasena", "otra-contrasena"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("No autenticado"));

        conToken(get("/api/usuarios/yo"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value(correoAdmin))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void sinTokenOTokenInvalidoDevuelve401EnFormatoProblemDetail() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("application/problem+json")))
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/productos").header(HttpHeaders.AUTHORIZATION, "Bearer no-es-un-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void operadorPuedeConsultarPeroNoModificarElCatalogoNiGestionarUsuarios() throws Exception {
        String correoOperador = "operador-api-" + sufijo + "@papertory.test";
        conToken(post("/api/usuarios"), tokenAdmin, Map.of(
                "nombre", "Operador " + sufijo,
                "correo", correoOperador,
                "contrasena", CONTRASENA,
                "rol", "OPERADOR"))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, containsString("/api/usuarios/")));

        String tokenOperador = login(correoOperador, CONTRASENA);

        conToken(get("/api/productos"), tokenOperador).andExpect(status().isOk());
        conToken(post("/api/proveedores"), tokenOperador, proveedor())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Acceso denegado"));
        conToken(get("/api/usuarios"), tokenOperador).andExpect(status().isForbidden());
    }

    @Test
    void usuarioDesactivadoNoPuedeUsarSuToken() throws Exception {
        String correo = "inactivo-api-" + sufijo + "@papertory.test";
        long id = idDe(conToken(post("/api/usuarios"), tokenAdmin, Map.of(
                "nombre", "Inactivo " + sufijo, "correo", correo, "contrasena", CONTRASENA, "rol", "OPERADOR"))
                .andExpect(status().isCreated()));
        String token = login(correo, CONTRASENA);

        conToken(put("/api/usuarios/" + id),
                tokenAdmin, Map.of("nombre", "Inactivo " + sufijo, "correo", correo, "rol", "OPERADOR", "activo", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));

        conToken(get("/api/productos"), token).andExpect(status().isUnauthorized());
    }

    @Test
    void contrasenaDeMasDe72BytesDevuelve400YNo500() throws Exception {
        // BCrypt admite como máximo 72 bytes: justo en el límite se acepta y se puede iniciar sesión
        String correo = "contrasena-larga-" + sufijo + "@papertory.test";
        String deSetentaYDos = "a".repeat(72);
        long id = idDe(conToken(post("/api/usuarios"), tokenAdmin, Map.of(
                "nombre", "Larga " + sufijo, "correo", correo, "contrasena", deSetentaYDos, "rol", "OPERADOR"))
                .andExpect(status().isCreated()));
        login(correo, deSetentaYDos);

        conToken(post("/api/usuarios"), tokenAdmin, Map.of(
                "nombre", "Larga 2 " + sufijo, "correo", "otra-" + correo, "contrasena", "a".repeat(73), "rol", "OPERADOR"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contrasena").exists());

        // El límite es en bytes: 40 eñes son 40 caracteres, pero 80 bytes en UTF-8
        conToken(put("/api/usuarios/" + id), tokenAdmin, Map.of(
                "nombre", "Larga " + sufijo, "correo", correo, "nuevaContrasena", "ñ".repeat(40),
                "rol", "OPERADOR", "activo", true))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nuevaContrasena").exists());
    }

    @Test
    void administradorNoPuedeEliminarseDesactivarseNiQuitarseElRol() throws Exception {
        long idAdmin = idDe(conToken(get("/api/usuarios/yo"), tokenAdmin));
        String nombre = "Admin " + sufijo;

        conToken(delete("/api/usuarios/" + idAdmin), tokenAdmin)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("No puedes eliminar tu propia cuenta"));
        conToken(put("/api/usuarios/" + idAdmin), tokenAdmin,
                Map.of("nombre", nombre, "correo", correoAdmin, "rol", "OPERADOR", "activo", true))
                .andExpect(status().isBadRequest());
        conToken(put("/api/usuarios/" + idAdmin), tokenAdmin,
                Map.of("nombre", nombre, "correo", correoAdmin, "rol", "ADMIN", "activo", false))
                .andExpect(status().isBadRequest());

        // El resto de sus datos sí puede cambiarlos, y sigue pudiendo usar su token
        conToken(put("/api/usuarios/" + idAdmin), tokenAdmin,
                Map.of("nombre", nombre + " editado", "correo", correoAdmin, "rol", "ADMIN", "activo", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value(nombre + " editado"));
        conToken(get("/api/usuarios"), tokenAdmin).andExpect(status().isOk());
    }

    @Test
    void operadorCambiaSuContrasenaSabiendoLaActual() throws Exception {
        String correo = "cambio-" + sufijo + "@papertory.test";
        conToken(post("/api/usuarios"), tokenAdmin, Map.of(
                "nombre", "Cambio " + sufijo, "correo", correo, "contrasena", CONTRASENA, "rol", "OPERADOR"))
                .andExpect(status().isCreated());
        String tokenOperador = login(correo, CONTRASENA);

        // Con la actual incorrecta: 400 (no 401, para que el front no cierre la sesión)
        conToken(put("/api/usuarios/yo/contrasena"), tokenOperador,
                Map.of("contrasenaActual", "no-es-esta", "nuevaContrasena", "contrasena-nueva"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La contraseña actual no es correcta"));
        conToken(put("/api/usuarios/yo/contrasena"), tokenOperador,
                Map.of("contrasenaActual", CONTRASENA, "nuevaContrasena", CONTRASENA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La nueva contraseña debe ser distinta de la actual"));
        conToken(put("/api/usuarios/yo/contrasena"), tokenOperador,
                Map.of("contrasenaActual", CONTRASENA, "nuevaContrasena", "corta"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nuevaContrasena").exists());

        conToken(put("/api/usuarios/yo/contrasena"), tokenOperador,
                Map.of("contrasenaActual", CONTRASENA, "nuevaContrasena", "contrasena-nueva"))
                .andExpect(status().isNoContent());

        // La anterior ya no vale y la nueva sí
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", correo, "contrasena", CONTRASENA))))
                .andExpect(status().isUnauthorized());
        login(correo, "contrasena-nueva");
    }

    // ---------------------------------------------------------------- Validación y errores

    @Test
    void validacionDevuelve400ConErroresPorCampo() throws Exception {
        conToken(post("/api/productos/merchandising"), tokenAdmin, Map.of(
                "nombre", "",
                "descripcion", "Camiseta",
                "codigo", "MER-" + sufijo,
                "color", "VERDE",
                "precio", "-1",
                "iva", "21"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.precio").value("El precio no puede ser negativo"));
    }

    @Test
    void recursoInexistenteDevuelve404YParametroMalFormado400() throws Exception {
        conToken(get("/api/productos/999999999"), tokenAdmin)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"));

        conToken(get("/api/productos/abc"), tokenAdmin).andExpect(status().isBadRequest());
        conToken(get("/api/existencias?idProducto=1&idLocalizacion=1"), tokenAdmin)
                .andExpect(status().isBadRequest());
    }

    @Test
    void codigoDeProductoDuplicadoDevuelve409() throws Exception {
        Map<String, Object> folleto = materialPromocional("FOL-" + sufijo);
        conToken(post("/api/productos/material-promocional"), tokenAdmin, folleto).andExpect(status().isCreated());
        conToken(post("/api/productos/material-promocional"), tokenAdmin, folleto)
                .andExpect(status().isConflict());
    }

    // ---------------------------------------------------------------- Flujo completo de inventario

    @Test
    void flujoCompletoRecepcionSalidaDevolucionYAjusteConEvento() throws Exception {
        long idProveedor = idDe(conToken(post("/api/proveedores"), tokenAdmin, proveedor())
                .andExpect(status().isCreated()));
        long idLocalizacion = idDe(conToken(post("/api/localizaciones"), tokenAdmin, Map.of(
                "nombre", "Almacén " + sufijo, "descripcion", "Estantería A"))
                .andExpect(status().isCreated()));
        long idProducto = idDe(conToken(post("/api/productos/material-promocional"), tokenAdmin,
                materialPromocional("POS-" + sufijo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoProducto").value("MATERIAL_PROMOCIONAL")));
        long idEvento = idDe(conToken(post("/api/eventos"), tokenAdmin, Map.of(
                "nombre", "Feria " + sufijo, "fecha", LocalDate.now().toString()))
                .andExpect(status().isCreated()));

        long idExistencia = idDe(conToken(post("/api/existencias"), tokenAdmin, Map.of(
                "idProducto", idProducto,
                "idLocalizacion", idLocalizacion,
                "idProveedor", idProveedor,
                "cantidadInicial", 10))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cantidadActual").value(10)));

        // Salida de 7 para el evento → saldo 3
        long idSalida = idDe(conToken(post("/api/movimientos"), tokenAdmin, Map.of(
                "idExistencia", idExistencia, "idEvento", idEvento, "cantidad", 7, "tipo", "SALIDA"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreEvento").value("Feria " + sufijo)));

        // Una salida de 5 dejaría saldo negativo → 409
        conToken(post("/api/movimientos"), tokenAdmin, Map.of(
                "idExistencia", idExistencia, "cantidad", 5, "tipo", "SALIDA"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("Saldo insuficiente")));

        // Ajuste sobre la salida: hereda existencia y evento → saldo 5
        conToken(post("/api/movimientos/ajustes"), tokenAdmin, Map.of(
                "idMovimientoOriginal", idSalida, "cantidad", 2, "tipo", "AJUSTE_ENTRADA"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idExistencia").value(idExistencia))
                .andExpect(jsonPath("$.idEvento").value(idEvento));

        // Un ajuste con tipo no corrector → 400
        conToken(post("/api/movimientos/ajustes"), tokenAdmin, Map.of(
                "idMovimientoOriginal", idSalida, "cantidad", 1, "tipo", "SALIDA"))
                .andExpect(status().isBadRequest());

        // Devolución de 1 → saldo 6
        conToken(post("/api/movimientos"), tokenAdmin, Map.of(
                "idExistencia", idExistencia, "cantidad", 1, "tipo", "DEVOLUCION"))
                .andExpect(status().isCreated());

        conToken(get("/api/existencias/" + idExistencia), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadActual").value(6));
        conToken(get("/api/productos/" + idProducto + "/stock"), tokenAdmin)
                .andExpect(jsonPath("$.cantidadTotal").value(6));
        conToken(get("/api/existencias/" + idExistencia + "/movimientos"), tokenAdmin)
                .andExpect(jsonPath("$.length()").value(3));
        conToken(get("/api/eventos/" + idEvento + "/movimientos"), tokenAdmin)
                .andExpect(jsonPath("$.length()").value(2));
        conToken(get("/api/localizaciones/" + idLocalizacion + "/existencias"), tokenAdmin)
                .andExpect(jsonPath("$[*].idExistencia", hasItem((int) idExistencia)));

        // Apertura: se fija una sola vez
        conToken(patch("/api/existencias/" + idExistencia + "/apertura"), tokenAdmin,
                Map.of("fechaApertura", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaApertura").value(LocalDate.now().toString()));
        conToken(patch("/api/existencias/" + idExistencia + "/apertura"), tokenAdmin,
                Map.of("fechaApertura", LocalDate.now().toString()))
                .andExpect(status().is4xxClientError());

        // Con existencias, el producto no se puede borrar, pero sí desactivar
        conToken(delete("/api/productos/" + idProducto), tokenAdmin).andExpect(status().isConflict());
        conToken(patch("/api/productos/" + idProducto + "/activo"), tokenAdmin, Map.of("activo", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }

    @Test
    void movimientoRegistraAlUsuarioDelTokenYBorrarUsuarioConHistorialLoAnonimiza() throws Exception {
        String correoOperador = "historial-api-" + sufijo + "@papertory.test";
        long idOperador = idDe(conToken(post("/api/usuarios"), tokenAdmin, Map.of(
                "nombre", "Historial " + sufijo, "correo", correoOperador, "contrasena", CONTRASENA,
                "rol", "OPERADOR")).andExpect(status().isCreated()));
        String tokenOperador = login(correoOperador, CONTRASENA);

        long idExistencia = crearExistencia(5);
        conToken(post("/api/movimientos"), tokenOperador, Map.of(
                "idExistencia", idExistencia, "cantidad", 1, "tipo", "PERDIDA"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").value(idOperador));

        conToken(delete("/api/usuarios/" + idOperador), tokenAdmin).andExpect(status().isNoContent());
        conToken(get("/api/usuarios/" + idOperador), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false))
                .andExpect(jsonPath("$.correo").value(endsWith("@invalid.example")));
        conToken(get("/api/usuarios/" + idOperador + "/movimientos"), tokenAdmin)
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", correoOperador, "contrasena", CONTRASENA))))
                .andExpect(status().isUnauthorized());
    }
}
