package org.marcesoft.backend.papertory;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de la API de los catálogos (proveedores, localizaciones, eventos y productos): edición, listados
 * con filtros y las reglas que impiden borrar lo que ya tiene existencias o movimientos asociados.
 * <p>
 * La base de datos {@code papertory_test} no se vacía entre pruebas: cada una usa su propio sufijo y
 * comprueba los listados con {@code hasItem} en vez de contar elementos.
 */
class CatalogoApiIntegracionTest extends ApiRestTestBase {

    // ---------------------------------------------------------------- Proveedores

    @Test
    void proveedorSeEditaFiltraPorVatYBorraSinPermitirVatDuplicado() throws Exception {
        Map<String, Object> datosA = proveedor();
        String vatA = (String) datosA.get("vatid");
        long idA = idDe(conToken(post("/api/proveedores"), tokenAdmin, datosA).andExpect(status().isCreated()));
        Map<String, Object> datosB = new HashMap<>(datosA);
        datosB.put("nombre", "Otra imprenta " + sufijo);
        datosB.put("vatid", "PT" + sufijo);
        long idB = idDe(conToken(post("/api/proveedores"), tokenAdmin, datosB).andExpect(status().isCreated()));

        conToken(get("/api/proveedores"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idProveedor", hasItem((int) idA)))
                .andExpect(jsonPath("$[*].idProveedor", hasItem((int) idB)));
        conToken(get("/api/proveedores").param("vatid", vatA), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idProveedor").value(idA));
        conToken(get("/api/proveedores").param("vatid", "XX-NO-EXISTE"), tokenAdmin)
                .andExpect(status().isNotFound());

        // Editar: cambia el nombre; poner el VAT de otro proveedor (al editar o al crear) es un conflicto
        Map<String, Object> editado = new HashMap<>(datosA);
        editado.put("nombre", "Imprenta renombrada " + sufijo);
        conToken(put("/api/proveedores/" + idA), tokenAdmin, editado)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Imprenta renombrada " + sufijo));
        Map<String, Object> conVatDeA = new HashMap<>(datosB);
        conVatDeA.put("vatid", vatA);
        conToken(put("/api/proveedores/" + idB), tokenAdmin, conVatDeA).andExpect(status().isConflict());
        conToken(post("/api/proveedores"), tokenAdmin, conVatDeA).andExpect(status().isConflict());

        // Sin existencias se puede borrar
        conToken(delete("/api/proveedores/" + idB), tokenAdmin).andExpect(status().isNoContent());
        conToken(get("/api/proveedores/" + idB), tokenAdmin).andExpect(status().isNotFound());
        conToken(delete("/api/proveedores/" + idB), tokenAdmin).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- Localizaciones

    @Test
    void localizacionSeListaEditaYBorra() throws Exception {
        long id = idDe(conToken(post("/api/localizaciones"), tokenAdmin, Map.of(
                "nombre", "Almacén " + sufijo, "descripcion", "Estantería C"))
                .andExpect(status().isCreated()));

        conToken(get("/api/localizaciones"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idLocalizacion", hasItem((int) id)));
        conToken(put("/api/localizaciones/" + id), tokenAdmin, Map.of(
                "nombre", "Almacén norte " + sufijo, "descripcion", "Estantería D"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Almacén norte " + sufijo))
                .andExpect(jsonPath("$.descripcion").value("Estantería D"));
        conToken(get("/api/localizaciones/" + id + "/existencias"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        conToken(delete("/api/localizaciones/" + id), tokenAdmin).andExpect(status().isNoContent());
        conToken(get("/api/localizaciones/" + id), tokenAdmin).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- Borrado con dependencias

    @Test
    void conExistenciasNoSeBorranProveedorLocalizacionNiProductoPeroElProductoSePuedeDesactivar() throws Exception {
        ResultActions existencia = conToken(get("/api/existencias/" + crearExistencia(5)), tokenAdmin);
        long idProveedor = campo(existencia, "idProveedor");
        long idLocalizacion = campo(existencia, "idLocalizacion");
        long idProducto = campo(existencia, "idProducto");

        conToken(delete("/api/proveedores/" + idProveedor), tokenAdmin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar el proveedor porque tiene existencias asociadas"));
        conToken(delete("/api/localizaciones/" + idLocalizacion), tokenAdmin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar la localización porque tiene existencias asociadas"));
        conToken(delete("/api/productos/" + idProducto), tokenAdmin)
                .andExpect(status().isConflict());

        // La alternativa para el producto es desactivarlo: deja de salir entre los activos
        conToken(patch("/api/productos/" + idProducto + "/activo"), tokenAdmin, Map.of("activo", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
        conToken(get("/api/productos").param("soloActivos", "true"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idProducto", not(hasItem((int) idProducto))));
        conToken(get("/api/productos/" + idProducto + "/existencias"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    // ---------------------------------------------------------------- Eventos

    @Test
    void eventosSeFiltranPorRangoDeFechasYSeEditan() throws Exception {
        // Un año lejano propio de esta prueba, para que el filtro no recoja eventos de otras
        int anio = 2200 + Math.floorMod(sufijo.hashCode(), 700);
        long idMarzo = idDe(conToken(post("/api/eventos"), tokenAdmin, Map.of(
                "nombre", "Feria de marzo " + sufijo, "fecha", LocalDate.of(anio, 3, 10).toString()))
                .andExpect(status().isCreated()));
        long idSeptiembre = idDe(conToken(post("/api/eventos"), tokenAdmin, Map.of(
                "nombre", "Congreso " + sufijo, "fecha", LocalDate.of(anio, 9, 20).toString()))
                .andExpect(status().isCreated()));

        String desde = LocalDate.of(anio, 3, 1).toString();
        String hasta = LocalDate.of(anio, 3, 31).toString();
        conToken(get("/api/eventos").param("desde", desde).param("hasta", hasta), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idEvento", hasItem((int) idMarzo)))
                .andExpect(jsonPath("$[*].idEvento", not(hasItem((int) idSeptiembre))));
        conToken(get("/api/eventos"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idEvento", hasItem((int) idSeptiembre)));

        // Solo una de las dos fechas, o el rango al revés: 400
        conToken(get("/api/eventos").param("desde", desde), tokenAdmin).andExpect(status().isBadRequest());
        conToken(get("/api/eventos").param("desde", hasta).param("hasta", desde), tokenAdmin)
                .andExpect(status().isBadRequest());

        // Al mover el congreso a marzo pasa a salir en el filtro
        conToken(put("/api/eventos/" + idSeptiembre), tokenAdmin, Map.of(
                "nombre", "Congreso adelantado " + sufijo, "fecha", LocalDate.of(anio, 3, 15).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Congreso adelantado " + sufijo));
        conToken(get("/api/eventos").param("desde", desde).param("hasta", hasta), tokenAdmin)
                .andExpect(jsonPath("$[*].idEvento", hasItem((int) idSeptiembre)));

        // Sin movimientos se puede borrar
        conToken(delete("/api/eventos/" + idMarzo), tokenAdmin).andExpect(status().isNoContent());
        conToken(get("/api/eventos/" + idMarzo), tokenAdmin).andExpect(status().isNotFound());
    }

    @Test
    void eventoConMovimientosNoSePuedeBorrar() throws Exception {
        long idExistencia = crearExistencia(5);
        long idEvento = idDe(conToken(post("/api/eventos"), tokenAdmin, Map.of(
                "nombre", "Feria " + sufijo, "fecha", LocalDate.now().toString())));
        conToken(post("/api/movimientos"), tokenAdmin, Map.of(
                "idExistencia", idExistencia, "idEvento", idEvento, "cantidad", 2, "tipo", "SALIDA"))
                .andExpect(status().isCreated());

        conToken(delete("/api/eventos/" + idEvento), tokenAdmin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar el evento porque tiene movimientos asociados"));
        conToken(get("/api/eventos/" + idEvento), tokenAdmin).andExpect(status().isOk());
    }

    // ---------------------------------------------------------------- Productos

    @Test
    void productosSeEditanSinCambiarDeTipoYSeFiltranPorTipoOCodigo() throws Exception {
        String codigoCamiseta = "CAM-" + sufijo;
        String codigoPoster = "POS-" + sufijo;
        Map<String, Object> camiseta = new HashMap<>(Map.of(
                "nombre", "Camiseta " + sufijo, "descripcion", "Camiseta de algodón", "codigo", codigoCamiseta,
                "talla", "M", "color", "VERDE", "precio", "15.00", "iva", "21"));
        long idCamiseta = idDe(conToken(post("/api/productos/merchandising"), tokenAdmin, camiseta)
                .andExpect(status().isCreated()));
        Map<String, Object> poster = new HashMap<>(materialPromocional(codigoPoster));
        long idPoster = idDe(conToken(post("/api/productos/material-promocional"), tokenAdmin, poster)
                .andExpect(status().isCreated()));

        // Editar cada uno por su ruta
        camiseta.put("precio", "12.50");
        camiseta.put("talla", "");
        conToken(put("/api/productos/merchandising/" + idCamiseta), tokenAdmin, camiseta)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(12.5))
                .andExpect(jsonPath("$.talla").doesNotExist());
        poster.put("ancho", "300");
        conToken(put("/api/productos/material-promocional/" + idPoster), tokenAdmin, poster)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ancho").value(300));

        // El tipo no se puede cambiar, y el código no se puede repetir
        conToken(put("/api/productos/material-promocional/" + idCamiseta), tokenAdmin, poster)
                .andExpect(status().isConflict());
        Map<String, Object> posterConCodigoRepetido = new HashMap<>(poster);
        posterConCodigoRepetido.put("codigo", codigoCamiseta);
        conToken(put("/api/productos/material-promocional/" + idPoster), tokenAdmin, posterConCodigoRepetido)
                .andExpect(status().isConflict());

        // Filtros del listado: por tipo o por código, pero solo uno a la vez
        conToken(get("/api/productos").param("tipo", "MERCHANDISING"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].codigo", hasItem(codigoCamiseta)))
                .andExpect(jsonPath("$[*].codigo", not(hasItem(codigoPoster))));
        conToken(get("/api/productos").param("codigo", codigoPoster), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idProducto").value(idPoster));
        conToken(get("/api/productos").param("tipo", "MERCHANDISING").param("codigo", codigoCamiseta), tokenAdmin)
                .andExpect(status().isBadRequest());

        // Sin existencias se puede borrar
        conToken(delete("/api/productos/" + idPoster), tokenAdmin).andExpect(status().isNoContent());
        conToken(get("/api/productos/" + idPoster), tokenAdmin).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- Utilidades

    private long campo(ResultActions resultado, String nombre) throws Exception {
        String json = resultado.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get(nombre).asLong();
    }
}
