package org.marcesoft.backend.papertory.dao;

import org.marcesoft.backend.papertory.modelo.Existencia;
import org.marcesoft.backend.papertory.modelo.ExistenciaStock;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para {@link Existencia} y su vista calculada {@link ExistenciaStock}.
 */
public interface ExistenciaDAO {

    Existencia guardar(Existencia existencia);

    Optional<Existencia> buscarPorId(Long idExistencia);

    /**
     * Obtiene la existencia aplicando un bloqueo pesimista ({@code SELECT ... FOR UPDATE})
     * para serializar operaciones concurrentes de stock dentro de la transacción.
     */
    Optional<Existencia> buscarPorIdConBloqueo(Long idExistencia);

    Optional<ExistenciaStock> buscarStockPorId(Long idExistencia);

    List<ExistenciaStock> listarConStock();

    List<ExistenciaStock> listarPorProductoConStock(Long idProducto);

    List<ExistenciaStock> listarPorLocalizacionConStock(Long idLocalizacion);

    long calcularStockTotalPorProducto(Long idProducto);
}
