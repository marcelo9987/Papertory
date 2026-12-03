package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Proyección de solo lectura sobre la vista {@code v_existencia_stock} de PostgreSQL,
 * que calcula el atributo derivado {@code cantidad_actual} a partir de {@code cantidad_inicial}
 * y la suma de movimientos asociados.
 */
@Entity
@Immutable
@Table(name = "v_existencia_stock")
public class ExistenciaStock {

    @Id
    @Column(name = "id_existencia")
    private Long idExistencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", insertable = false, updatable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_localizacion", insertable = false, updatable = false)
    private Localizacion localizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proveedor", insertable = false, updatable = false)
    private Proveedor proveedor;

    @Column(name = "fecha_entrada", insertable = false, updatable = false)
    private LocalDate fechaEntrada;

    @Column(name = "fecha_apertura", insertable = false, updatable = false)
    private LocalDate fechaApertura;

    @Column(name = "cantidad_inicial", insertable = false, updatable = false)
    private Integer cantidadInicial;

    @Column(name = "cantidad_actual", insertable = false, updatable = false)
    private Long cantidadActual;

    protected ExistenciaStock() {
    }

    public Long getIdExistencia() {
        return idExistencia;
    }

    public Producto getProducto() {
        return producto;
    }

    public Localizacion getLocalizacion() {
        return localizacion;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    public Integer getCantidadInicial() {
        return cantidadInicial;
    }

    public Long getCantidadActual() {
        return cantidadActual;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExistenciaStock other)) return false;
        return idExistencia != null && Objects.equals(idExistencia, other.idExistencia);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
