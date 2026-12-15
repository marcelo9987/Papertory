package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad que representa una remesa o lote físico de un producto recibido de un proveedor.
 * <p>
 * Tras su creación, {@code producto}, {@code localizacion}, {@code proveedor},
 * {@code fechaEntrada} y {@code cantidadInicial} son inmutables. Solo {@code fechaApertura}
 * puede pasar una única vez de {@code null} a una fecha válida.
 */
@Entity
@Table(name = "existencia")
public class Existencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_existencia")
    private Long idExistencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false, updatable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_localizacion", nullable = false, updatable = false)
    private Localizacion localizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_proveedor", nullable = false, updatable = false)
    private Proveedor proveedor;

    @Column(name = "fecha_entrada", nullable = false, updatable = false)
    private LocalDate fechaEntrada;

    @Column(name = "fecha_apertura")
    private LocalDate fechaApertura;

    @Column(name = "cantidad_inicial", nullable = false, updatable = false)
    private Integer cantidadInicial;

    public Existencia() {
    }

    public Existencia(Producto producto, Localizacion localizacion, Proveedor proveedor,
                      LocalDate fechaEntrada, LocalDate fechaApertura, Integer cantidadInicial) {
        this.producto = producto;
        this.localizacion = localizacion;
        this.proveedor = proveedor;
        this.fechaEntrada = fechaEntrada != null ? fechaEntrada : LocalDate.now();
        this.fechaApertura = fechaApertura;
        this.cantidadInicial = cantidadInicial;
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

    public void setFechaApertura(LocalDate fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public Integer getCantidadInicial() {
        return cantidadInicial;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Existencia other)) return false;
        return idExistencia != null && Objects.equals(idExistencia, other.idExistencia);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
