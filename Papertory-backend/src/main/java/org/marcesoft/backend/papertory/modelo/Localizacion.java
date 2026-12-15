package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;

import java.util.Objects;

/**
 * Entidad que representa una ubicación física donde se almacenan existencias.
 */
@Entity
@Table(name = "localizacion")
public class Localizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_localizacion")
    private Long idLocalizacion;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    public Localizacion() {
    }

    public Localizacion(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public Long getIdLocalizacion() {
        return idLocalizacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Localizacion other)) return false;
        return idLocalizacion != null && Objects.equals(idLocalizacion, other.idLocalizacion);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
