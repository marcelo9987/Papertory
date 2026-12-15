package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimientoType;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad inmutable que representa un movimiento de stock en el libro de registro
 * ({@code immutable ledger}). No puede modificarse ni eliminarse tras su inserción.
 */
@Entity
@Immutable
@Table(name = "movimiento")
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Long idMovimiento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_existencia", nullable = false, updatable = false)
    private Existencia existencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evento", updatable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, updatable = false)
    private Usuario usuario;

    @Column(name = "fecha", nullable = false, updatable = false)
    private LocalDate fecha;

    @Column(name = "cantidad", nullable = false, updatable = false)
    private Integer cantidad;

    @Type(TipoMovimientoType.class)
    @Column(name = "tipo", nullable = false, updatable = false, columnDefinition = "movimiento_tipo")
    private TipoMovimiento tipo;

    protected Movimiento() {
    }

    public Movimiento(Existencia existencia, Evento evento, Usuario usuario,
                      LocalDate fecha, Integer cantidad, TipoMovimiento tipo) {
        this.existencia = existencia;
        this.evento = evento;
        this.usuario = usuario;
        this.fecha = fecha != null ? fecha : LocalDate.now();
        this.cantidad = cantidad;
        this.tipo = tipo;
    }

    public Long getIdMovimiento() {
        return idMovimiento;
    }

    public Existencia getExistencia() {
        return existencia;
    }

    public Evento getEvento() {
        return evento;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Movimiento other)) return false;
        return idMovimiento != null && Objects.equals(idMovimiento, other.idMovimiento);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
