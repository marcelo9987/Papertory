package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.existencia.ExistenciaDTO;
import org.marcesoft.backend.papertory.dto.localizacion.GuardarLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.localizacion.LocalizacionDTO;
import org.marcesoft.backend.papertory.fachada.FachadaExistencia;
import org.marcesoft.backend.papertory.fachada.FachadaLocalizacion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Gestión de localizaciones físicas de almacenamiento.
 */
@RestController
@RequestMapping(LocalizacionControlador.RUTA)
public class LocalizacionControlador {

    static final String RUTA = "/api/localizaciones";

    private final FachadaLocalizacion fachadaLocalizacion;
    private final FachadaExistencia fachadaExistencia;

    public LocalizacionControlador(FachadaLocalizacion fachadaLocalizacion,
                                   FachadaExistencia fachadaExistencia) {
        this.fachadaLocalizacion = fachadaLocalizacion;
        this.fachadaExistencia = fachadaExistencia;
    }

    @GetMapping
    public List<LocalizacionDTO> listar() {
        return fachadaLocalizacion.listarTodas();
    }

    @GetMapping("/{id}")
    public LocalizacionDTO obtener(@PathVariable Long id) {
        return fachadaLocalizacion.obtenerPorId(id);
    }

    /**
     * Existencias (remesas) guardadas en la localización, con su saldo actual.
     */
    @GetMapping("/{id}/existencias")
    public List<ExistenciaDTO> existencias(@PathVariable Long id) {
        fachadaLocalizacion.obtenerPorId(id);
        return fachadaExistencia.listarPorLocalizacion(id);
    }

    @PostMapping
    public ResponseEntity<LocalizacionDTO> crear(@Valid @RequestBody GuardarLocalizacionDTO dto) {
        LocalizacionDTO creada = fachadaLocalizacion.crear(dto);
        return Respuestas.creado(RUTA, creada.idLocalizacion(), creada);
    }

    @PutMapping("/{id}")
    public LocalizacionDTO actualizar(@PathVariable Long id, @Valid @RequestBody GuardarLocalizacionDTO dto) {
        return fachadaLocalizacion.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        fachadaLocalizacion.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
