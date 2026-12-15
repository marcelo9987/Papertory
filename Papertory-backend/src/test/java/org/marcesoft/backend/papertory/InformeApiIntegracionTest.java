package org.marcesoft.backend.papertory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de los informes de inventario ({@code /api/informes}).
 * <p>
 * Escenario (todo con fecha de hoy):
 * <ul>
 *   <li>Póster {@code P}: lote de 10 en el almacén A y lote de 4 en el almacén B.</li>
 *   <li>Evento E: salida de 7 desde A, ajuste de entrada de 2 sobre esa salida y devolución de 1 → A = 6.</li>
 *   <li>Pérdida de 1 en B sin evento → B = 3. Stock total de P = 9.</li>
 *   <li>Camiseta {@code Q}: activa y sin existencias. Taza {@code R}: desactivada y sin existencias.</li>
 * </ul>
 * La base de datos es compartida, así que las comprobaciones se limitan a los datos de este escenario.
 */
class InformeApiIntegracionTest extends ApiRestTestBase {

    private final String hoy = LocalDate.now().toString();

    private String codigoP;
    private String codigoQ;
    private String codigoR;
    private long idLocalizacionA;
    private long idEvento;

    @BeforeEach
    void prepararEscenario() throws Exception {
        codigoP = "INF-P-" + sufijo;
        codigoQ = "INF-Q-" + sufijo;
        codigoR = "INF-R-" + sufijo;

        long idProveedor = idDe(conToken(post("/api/proveedores"), tokenAdmin, proveedor()));
        idLocalizacionA = idDe(conToken(post("/api/localizaciones"), tokenAdmin,
                Map.of("nombre", "A " + sufijo, "descripcion", "Almacén A")));
        long idLocalizacionB = idDe(conToken(post("/api/localizaciones"), tokenAdmin,
                Map.of("nombre", "B " + sufijo, "descripcion", "Almacén B")));

        long idP = idDe(conToken(post("/api/productos/material-promocional"), tokenAdmin,
                materialPromocional(codigoP)));
        conToken(post("/api/productos/merchandising"), tokenAdmin, merchandising(codigoQ))
                .andExpect(status().isCreated());
        long idR = idDe(conToken(post("/api/productos/merchandising"), tokenAdmin, merchandising(codigoR)));
        conToken(patch("/api/productos/" + idR + "/activo"), tokenAdmin, Map.of("activo", false))
                .andExpect(status().isOk());

        long loteA = idDe(conToken(post("/api/existencias"), tokenAdmin, Map.of("idProducto", idP,
                "idLocalizacion", idLocalizacionA, "idProveedor", idProveedor, "cantidadInicial", 10)));
        long loteB = idDe(conToken(post("/api/existencias"), tokenAdmin, Map.of("idProducto", idP,
                "idLocalizacion", idLocalizacionB, "idProveedor", idProveedor, "cantidadInicial", 4)));

        idEvento = idDe(conToken(post("/api/eventos"), tokenAdmin,
                Map.of("nombre", "Congreso " + sufijo, "fecha", hoy)));

        long idSalida = idDe(conToken(post("/api/movimientos"), tokenAdmin, Map.of(
                "idExistencia", loteA, "idEvento", idEvento, "cantidad", 7, "tipo", "SALIDA")));
        conToken(post("/api/movimientos/ajustes"), tokenAdmin, Map.of(
                "idMovimientoOriginal", idSalida, "cantidad", 2, "tipo", "AJUSTE_ENTRADA"))
                .andExpect(status().isCreated());
        conToken(post("/api/movimientos"), tokenAdmin, Map.of(
                "idExistencia", loteA, "idEvento", idEvento, "cantidad", 1, "tipo", "DEVOLUCION"))
                .andExpect(status().isCreated());
        conToken(post("/api/movimientos"), tokenAdmin, Map.of(
                "idExistencia", loteB, "cantidad", 1, "tipo", "PERDIDA"))
                .andExpect(status().isCreated());
    }

    @Test
    void stockPorProductoIncluyeDesglosePorLocalizacionYProductosSinExistencias() throws Exception {
        conToken(get("/api/informes/stock"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath(filtro(codigoP) + ".stockTotal", contains(9)))
                .andExpect(jsonPath(filtro(codigoP) + ".existenciasConSaldo", contains(2)))
                .andExpect(jsonPath(filtro(codigoP) + ".localizaciones.length()", contains(2)))
                .andExpect(jsonPath(filtro(codigoQ) + ".stockTotal", contains(0)))
                .andExpect(jsonPath(filtro(codigoR) + ".activo", contains(false)));

        conToken(get("/api/informes/stock?soloActivos=true&tipo=MERCHANDISING"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].codigo", hasItem(codigoQ)))
                .andExpect(jsonPath("$[*].codigo", not(hasItem(codigoP))))
                .andExpect(jsonPath("$[*].codigo", not(hasItem(codigoR))));
    }

    @Test
    void stockBajoDevuelveSoloProductosActivosBajoElUmbral() throws Exception {
        conToken(get("/api/informes/stock-bajo?umbral=0"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].codigo", hasItem(codigoQ)))
                .andExpect(jsonPath("$[*].codigo", not(hasItem(codigoP))))
                .andExpect(jsonPath("$[*].codigo", not(hasItem(codigoR))));

        conToken(get("/api/informes/stock-bajo?umbral=9"), tokenAdmin)
                .andExpect(jsonPath("$[*].codigo", hasItem(codigoP)));

        conToken(get("/api/informes/stock-bajo?umbral=-1"), tokenAdmin).andExpect(status().isBadRequest());
        conToken(get("/api/informes/stock-bajo"), tokenAdmin).andExpect(status().isBadRequest());
    }

    @Test
    void stockPorLocalizacionMuestraElContenidoDeCadaAlmacen() throws Exception {
        String localizacionA = "$[?(@.idLocalizacion == " + idLocalizacionA + ")]";
        conToken(get("/api/informes/localizaciones"), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath(localizacionA + ".totalUnidades", contains(6)))
                .andExpect(jsonPath(localizacionA + ".productos[*].codigo", contains(codigoP)));
    }

    @Test
    void consumoPorEventoDescuentaDevolucionesYAjustes() throws Exception {
        conToken(get("/api/informes/eventos/" + idEvento), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totales.salidas").value(7))
                .andExpect(jsonPath("$.totales.ajustesEntrada").value(2))
                .andExpect(jsonPath("$.totales.devoluciones").value(1))
                .andExpect(jsonPath("$.totales.perdidas").value(0))
                .andExpect(jsonPath("$.consumoNeto").value(4))
                .andExpect(jsonPath("$.productos.length()").value(1))
                .andExpect(jsonPath("$.productos[0].codigo").value(codigoP));

        conToken(get("/api/informes/eventos?desde=" + hoy + "&hasta=" + hoy), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.idEvento == " + idEvento + ")].consumoNeto", contains(4)));

        conToken(get("/api/informes/eventos/999999999"), tokenAdmin).andExpect(status().isNotFound());
        conToken(get("/api/informes/eventos?desde=" + hoy), tokenAdmin).andExpect(status().isBadRequest());
    }

    @Test
    void resumenDeMovimientosAgregaPorProductoYTipoEnElPeriodo() throws Exception {
        String producto = "$.productos" + filtro(codigoP).substring(1);
        conToken(get("/api/informes/movimientos?desde=" + hoy + "&hasta=" + hoy), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath(producto + ".movimientos.salidas", contains(7)))
                .andExpect(jsonPath(producto + ".movimientos.devoluciones", contains(1)))
                .andExpect(jsonPath(producto + ".movimientos.perdidas", contains(1)))
                .andExpect(jsonPath(producto + ".movimientos.ajustesEntrada", contains(2)))
                .andExpect(jsonPath(producto + ".movimientos.variacionNeta", contains(-5)))
                .andExpect(jsonPath(producto + ".consumoNeto", contains(5)));

        String manana = LocalDate.now().plusDays(1).toString();
        conToken(get("/api/informes/movimientos?desde=" + manana), tokenAdmin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productos", empty()))
                .andExpect(jsonPath("$.totales.salidas").value(0));

        conToken(get("/api/informes/movimientos?desde=" + manana + "&hasta=" + hoy), tokenAdmin)
                .andExpect(status().isBadRequest());
    }

    @Test
    void losInformesSonAccesiblesParaOperadoresYRequierenToken() throws Exception {
        String correo = "operador-inf-" + sufijo + "@papertory.test";
        conToken(post("/api/usuarios"), tokenAdmin, Map.of(
                "nombre", "Operador " + sufijo, "correo", correo, "contrasena", CONTRASENA, "rol", "OPERADOR"))
                .andExpect(status().isCreated());

        conToken(get("/api/informes/stock"), login(correo, CONTRASENA)).andExpect(status().isOk());
        mockMvc.perform(get("/api/informes/stock")).andExpect(status().isUnauthorized());
    }

    private Map<String, Object> merchandising(String codigo) {
        return Map.of(
                "nombre", "Merch " + codigo,
                "descripcion", "Artículo de merchandising",
                "codigo", codigo,
                "color", "AZUL",
                "precio", "8.50",
                "iva", "21");
    }

    private static String filtro(String codigo) {
        return "$[?(@.codigo == '" + codigo + "')]";
    }
}
