package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;
import org.hibernate.annotations.Type;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;
import org.marcesoft.backend.papertory.modelo.enums.TipoProductoType;

import java.util.Objects;

/**
 * Superclase abstracta del catálogo de productos.
 * <p>
 * Mapeada mediante herencia {@link InheritanceType#JOINED} sobre las tablas
 * {@code producto}, {@code materialpromocional} y {@code merchandising}, respetando
 * el discriminador inmutable {@code tipo_producto} y los triggers diferidos en PostgreSQL.
 */
@Entity
@Table(name = "producto")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long idProducto;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    @Column(name = "codigo", nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(name = "activo", nullable = false)
    private Boolean activo = Boolean.TRUE;

    @Type(TipoProductoType.class)
    @Column(name = "tipo_producto", nullable = false, updatable = false, columnDefinition = "producto_tipo")
    private TipoProducto tipoProducto;

    protected Producto() {
    }

    protected Producto(String nombre, String descripcion, String codigo, TipoProducto tipoProducto) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.codigo = codigo;
        this.tipoProducto = tipoProducto;
        this.activo = Boolean.TRUE;
    }

    public Long getIdProducto() {
        return idProducto;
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

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public boolean estaActivo() {
        return Boolean.TRUE.equals(activo);
    }

    public TipoProducto getTipoProducto() {
        return tipoProducto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto other)) return false;
        return idProducto != null && Objects.equals(idProducto, other.idProducto);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
