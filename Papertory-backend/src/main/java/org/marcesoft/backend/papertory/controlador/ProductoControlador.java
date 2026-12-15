package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.existencia.ExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.StockProductoDTO;
import org.marcesoft.backend.papertory.dto.producto.CambiarEstadoActivoDTO;
import org.marcesoft.backend.papertory.dto.producto.GuardarMaterialPromocionalDTO;
import org.marcesoft.backend.papertory.dto.producto.GuardarMerchandisingDTO;
import org.marcesoft.backend.papertory.dto.producto.ProductoDTO;
import org.marcesoft.backend.papertory.fachada.FachadaExistencia;
import org.marcesoft.backend.papertory.fachada.FachadaProducto;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Catálogo de productos: material promocional y merchandising.
 * <p>
 * El alta y la modificación usan subrutas por tipo porque cada subclase tiene atributos propios
 * y {@code tipo_producto} es inmutable.
 */
@RestController
@RequestMapping(ProductoControlador.RUTA)
public class ProductoControlador {

    static final String RUTA = "/api/productos";

    private final FachadaProducto fachadaProducto;
    private final FachadaExistencia fachadaExistencia;

    public ProductoControlador(FachadaProducto fachadaProducto, FachadaExistencia fachadaExistencia) {
        this.fachadaProducto = fachadaProducto;
        this.fachadaExistencia = fachadaExistencia;
    }

    /**
     * Filtros opcionales (excluyentes): {@code ?tipo=MATERIAL_PROMOCIONAL|MERCHANDISING},
     * {@code ?soloActivos=true} o {@code ?codigo=}.
     */
    @GetMapping
    public List<ProductoDTO> listar(@RequestParam(required = false) TipoProducto tipo,
                                    @RequestParam(required = false) Boolean soloActivos,
                                    @RequestParam(required = false) String codigo) {
        Respuestas.comoMaximoUnFiltro(tipo, soloActivos, codigo);
        if (tipo != null) {
            return fachadaProducto.listarPorTipo(tipo);
        }
        if (codigo != null) {
            return List.of(fachadaProducto.obtenerPorCodigo(codigo));
        }
        if (Boolean.TRUE.equals(soloActivos)) {
            return fachadaProducto.listarActivos();
        }
        return fachadaProducto.listarTodos();
    }

    @GetMapping("/{id}")
    public ProductoDTO obtener(@PathVariable Long id) {
        return fachadaProducto.obtenerPorId(id);
    }

    /**
     * Existencias (remesas) del producto con su saldo actual.
     */
    @GetMapping("/{id}/existencias")
    public List<ExistenciaDTO> existencias(@PathVariable Long id) {
        fachadaProducto.obtenerPorId(id);
        return fachadaExistencia.listarPorProducto(id);
    }

    /**
     * Saldo total del producto sumando todas sus existencias.
     */
    @GetMapping("/{id}/stock")
    public StockProductoDTO stock(@PathVariable Long id) {
        fachadaProducto.obtenerPorId(id);
        return new StockProductoDTO(id, fachadaExistencia.obtenerStockTotalPorProducto(id));
    }

    @PostMapping("/material-promocional")
    public ResponseEntity<ProductoDTO> crearMaterialPromocional(
            @Valid @RequestBody GuardarMaterialPromocionalDTO dto) {
        ProductoDTO creado = fachadaProducto.crearMaterialPromocional(dto);
        return Respuestas.creado(RUTA, creado.idProducto(), creado);
    }

    @PostMapping("/merchandising")
    public ResponseEntity<ProductoDTO> crearMerchandising(@Valid @RequestBody GuardarMerchandisingDTO dto) {
        ProductoDTO creado = fachadaProducto.crearMerchandising(dto);
        return Respuestas.creado(RUTA, creado.idProducto(), creado);
    }

    @PutMapping("/material-promocional/{id}")
    public ProductoDTO actualizarMaterialPromocional(@PathVariable Long id,
                                                     @Valid @RequestBody GuardarMaterialPromocionalDTO dto) {
        return fachadaProducto.actualizarMaterialPromocional(id, dto);
    }

    @PutMapping("/merchandising/{id}")
    public ProductoDTO actualizarMerchandising(@PathVariable Long id,
                                               @Valid @RequestBody GuardarMerchandisingDTO dto) {
        return fachadaProducto.actualizarMerchandising(id, dto);
    }

    @PatchMapping("/{id}/activo")
    public ProductoDTO cambiarEstadoActivo(@PathVariable Long id,
                                           @Valid @RequestBody CambiarEstadoActivoDTO dto) {
        return fachadaProducto.cambiarEstadoActivo(id, dto.activo());
    }

    /**
     * Solo es posible si el producto no tiene existencias; en caso contrario, desactivarlo.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        fachadaProducto.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
