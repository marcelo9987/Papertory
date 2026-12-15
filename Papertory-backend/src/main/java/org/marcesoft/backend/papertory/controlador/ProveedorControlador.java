package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.proveedor.GuardarProveedorDTO;
import org.marcesoft.backend.papertory.dto.proveedor.ProveedorDTO;
import org.marcesoft.backend.papertory.fachada.FachadaProveedor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Gestión de proveedores.
 */
@RestController
@RequestMapping(ProveedorControlador.RUTA)
public class ProveedorControlador {

    static final String RUTA = "/api/proveedores";

    private final FachadaProveedor fachadaProveedor;

    public ProveedorControlador(FachadaProveedor fachadaProveedor) {
        this.fachadaProveedor = fachadaProveedor;
    }

    /**
     * Lista todos los proveedores o, con {@code ?vatid=}, devuelve el que tiene ese identificador fiscal.
     */
    @GetMapping
    public List<ProveedorDTO> listar(@RequestParam(required = false) String vatid) {
        if (vatid != null) {
            return List.of(fachadaProveedor.obtenerPorVatid(vatid));
        }
        return fachadaProveedor.listarTodos();
    }

    @GetMapping("/{id}")
    public ProveedorDTO obtener(@PathVariable Long id) {
        return fachadaProveedor.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<ProveedorDTO> crear(@Valid @RequestBody GuardarProveedorDTO dto) {
        ProveedorDTO creado = fachadaProveedor.crear(dto);
        return Respuestas.creado(RUTA, creado.idProveedor(), creado);
    }

    @PutMapping("/{id}")
    public ProveedorDTO actualizar(@PathVariable Long id, @Valid @RequestBody GuardarProveedorDTO dto) {
        return fachadaProveedor.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        fachadaProveedor.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
