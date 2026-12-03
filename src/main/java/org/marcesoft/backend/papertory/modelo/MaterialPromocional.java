package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;

import java.math.BigDecimal;

/**
 * Subclase de producto correspondiente al material promocional gratuito
 * (folletos, pegatinas, postales, pósteres, etc.).
 */
@Entity
@Table(name = "materialpromocional")
@PrimaryKeyJoinColumn(name = "id_producto")
public class MaterialPromocional extends Producto {

    @Column(name = "tipo", nullable = false, length = 50)
    private String tipo;

    @Column(name = "ancho", nullable = false, precision = 10, scale = 2)
    private BigDecimal ancho;

    @Column(name = "alto", nullable = false, precision = 10, scale = 2)
    private BigDecimal alto;

    public MaterialPromocional() {
        super();
    }

    public MaterialPromocional(String nombre, String descripcion, String codigo,
                               String tipo, BigDecimal ancho, BigDecimal alto) {
        super(nombre, descripcion, codigo, TipoProducto.MATERIAL_PROMOCIONAL);
        this.tipo = tipo;
        this.ancho = ancho;
        this.alto = alto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getAncho() {
        return ancho;
    }

    public void setAncho(BigDecimal ancho) {
        this.ancho = ancho;
    }

    public BigDecimal getAlto() {
        return alto;
    }

    public void setAlto(BigDecimal alto) {
        this.alto = alto;
    }
}
