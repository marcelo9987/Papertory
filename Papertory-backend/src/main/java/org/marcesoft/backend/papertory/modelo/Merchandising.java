package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;
import org.marcesoft.backend.papertory.modelo.enums.ColorMerchandising;
import org.marcesoft.backend.papertory.modelo.enums.ColorMerchandisingConverter;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;

import java.math.BigDecimal;

/**
 * Subclase de producto correspondiente a artículos de merchandising de venta.
 */
@Entity
@Table(name = "merchandising")
@PrimaryKeyJoinColumn(name = "id_producto")
public class Merchandising extends Producto {

    @Column(name = "talla", length = 20)
    private String talla;

    @Convert(converter = ColorMerchandisingConverter.class)
    @Column(name = "color", nullable = false, length = 30)
    private ColorMerchandising color;

    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "iva", nullable = false, precision = 5, scale = 2)
    private BigDecimal iva;

    public Merchandising() {
        super();
    }

    public Merchandising(String nombre, String descripcion, String codigo,
                         String talla, ColorMerchandising color, BigDecimal precio, BigDecimal iva) {
        super(nombre, descripcion, codigo, TipoProducto.MERCHANDISING);
        this.talla = talla;
        this.color = color;
        this.precio = precio;
        this.iva = iva;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public ColorMerchandising getColor() {
        return color;
    }

    public void setColor(ColorMerchandising color) {
        this.color = color;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public BigDecimal getIva() {
        return iva;
    }

    public void setIva(BigDecimal iva) {
        this.iva = iva;
    }
}
