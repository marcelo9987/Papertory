package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad que representa un evento de la fundación al que pueden asociarse movimientos.
 */
@Entity
@Table(name = "evento")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Long idEvento;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    public Evento() {
    }

    public Evento(String nombre, LocalDate fecha) {
        this.nombre = nombre;
        this.fecha = fecha;
    }

    public Long getIdEvento() {
        return idEvento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Evento other)) return false;
        return idEvento != null && Objects.equals(idEvento, other.idEvento);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
