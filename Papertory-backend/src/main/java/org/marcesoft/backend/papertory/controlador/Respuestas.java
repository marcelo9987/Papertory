package org.marcesoft.backend.papertory.controlador;

import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Arrays;
import java.util.Objects;

/**
 * Utilidades comunes de los controladores REST.
 */
final class Respuestas {

    private Respuestas() {
    }

    /**
     * {@code 201 Created} con cabecera {@code Location} apuntando a {@code <recurso>/{id}}.
     *
     * @param base ruta de la colección (p. ej. {@code /api/proveedores})
     */
    static <T> ResponseEntity<T> creado(String base, Long id, T cuerpo) {
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(base + "/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(ubicacion).body(cuerpo);
    }

    /**
     * Comprueba que, como mucho, se haya indicado uno de los filtros opcionales de un listado.
     */
    static void comoMaximoUnFiltro(Object... filtros) {
        long indicados = Arrays.stream(filtros).filter(Objects::nonNull).count();
        if (indicados > 1) {
            throw new ReglaNegocioExcepcion("Solo se puede aplicar un filtro a la vez en este listado");
        }
    }
}
