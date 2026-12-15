package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.ProductoDAO;
import org.marcesoft.backend.papertory.dto.producto.GuardarMaterialPromocionalDTO;
import org.marcesoft.backend.papertory.dto.producto.GuardarMerchandisingDTO;
import org.marcesoft.backend.papertory.dto.producto.ProductoDTO;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaProducto;
import org.marcesoft.backend.papertory.modelo.MaterialPromocional;
import org.marcesoft.backend.papertory.modelo.Merchandising;
import org.marcesoft.backend.papertory.modelo.Producto;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Implementación de {@link FachadaProducto} respetando la herencia disjunta y total
 * e inmutabilidad del discriminador {@code tipo_producto}.
 */
@Service
@Validated
public class FachadaProductoImpl implements FachadaProducto {

    private final ProductoDAO productoDAO;

    public FachadaProductoImpl(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoDTO crearMaterialPromocional(GuardarMaterialPromocionalDTO dto) {
        String codigo = dto.codigo().trim();
        if (productoDAO.existePorCodigo(codigo)) {
            throw new ConflictoEstadoExcepcion("Ya existe un producto con el código: " + codigo);
        }

        MaterialPromocional material = new MaterialPromocional(
                dto.nombre().trim(),
                dto.descripcion().trim(),
                codigo,
                dto.tipo().trim(),
                dto.ancho(),
                dto.alto()
        );
        return aDTO(productoDAO.guardar(material));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoDTO crearMerchandising(GuardarMerchandisingDTO dto) {
        String codigo = dto.codigo().trim();
        if (productoDAO.existePorCodigo(codigo)) {
            throw new ConflictoEstadoExcepcion("Ya existe un producto con el código: " + codigo);
        }

        String tallaLimpia = dto.talla() != null && !dto.talla().isBlank() ? dto.talla().trim() : null;
        Merchandising merchandising = new Merchandising(
                dto.nombre().trim(),
                dto.descripcion().trim(),
                codigo,
                tallaLimpia,
                dto.color(),
                dto.precio(),
                dto.iva()
        );
        return aDTO(productoDAO.guardar(merchandising));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoDTO actualizarMaterialPromocional(Long idProducto, GuardarMaterialPromocionalDTO dto) {
        Producto producto = buscarEntidad(idProducto);
        if (!(producto instanceof MaterialPromocional material)) {
            throw new ConflictoEstadoExcepcion(
                    "El tipo de un producto es inmutable: el producto " + idProducto + " no es material promocional");
        }

        String codigo = dto.codigo().trim();
        if (productoDAO.existePorCodigoExcluyendoId(codigo, idProducto)) {
            throw new ConflictoEstadoExcepcion("Ya existe otro producto con el código: " + codigo);
        }

        material.setNombre(dto.nombre().trim());
        material.setDescripcion(dto.descripcion().trim());
        material.setCodigo(codigo);
        material.setTipo(dto.tipo().trim());
        material.setAncho(dto.ancho());
        material.setAlto(dto.alto());

        return aDTO(productoDAO.guardar(material));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoDTO actualizarMerchandising(Long idProducto, GuardarMerchandisingDTO dto) {
        Producto producto = buscarEntidad(idProducto);
        if (!(producto instanceof Merchandising merchandising)) {
            throw new ConflictoEstadoExcepcion(
                    "El tipo de un producto es inmutable: el producto " + idProducto + " no es merchandising");
        }

        String codigo = dto.codigo().trim();
        if (productoDAO.existePorCodigoExcluyendoId(codigo, idProducto)) {
            throw new ConflictoEstadoExcepcion("Ya existe otro producto con el código: " + codigo);
        }

        String tallaLimpia = dto.talla() != null && !dto.talla().isBlank() ? dto.talla().trim() : null;
        merchandising.setNombre(dto.nombre().trim());
        merchandising.setDescripcion(dto.descripcion().trim());
        merchandising.setCodigo(codigo);
        merchandising.setTalla(tallaLimpia);
        merchandising.setColor(dto.color());
        merchandising.setPrecio(dto.precio());
        merchandising.setIva(dto.iva());

        return aDTO(productoDAO.guardar(merchandising));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoDTO cambiarEstadoActivo(Long idProducto, boolean activo) {
        Producto producto = buscarEntidad(idProducto);
        producto.setActivo(activo);
        return aDTO(productoDAO.guardar(producto));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ProductoDTO obtenerPorId(Long idProducto) {
        return aDTO(buscarEntidad(idProducto));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ProductoDTO obtenerPorCodigo(String codigo) {
        Producto producto = productoDAO.buscarPorCodigo(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Producto no encontrado con código: " + codigo));
        return aDTO(producto);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public List<ProductoDTO> listarTodos() {
        return productoDAO.listarTodos().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public List<ProductoDTO> listarActivos() {
        return productoDAO.listarActivos().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public List<ProductoDTO> listarPorTipo(TipoProducto tipoProducto) {
        return productoDAO.listarPorTipo(tipoProducto).stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(Long idProducto) {
        Producto producto = buscarEntidad(idProducto);
        if (productoDAO.tieneExistencias(idProducto)) {
            throw new ConflictoEstadoExcepcion(
                    "No se puede eliminar el producto porque tiene existencias asociadas; puede desactivarlo");
        }
        productoDAO.eliminar(producto);
    }

    private Producto buscarEntidad(Long idProducto) {
        return productoDAO.buscarPorId(idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Producto no encontrado con id: " + idProducto));
    }

    private ProductoDTO aDTO(Producto p) {
        if (p instanceof MaterialPromocional mp) {
            return new ProductoDTO(
                    mp.getIdProducto(),
                    mp.getNombre(),
                    mp.getDescripcion(),
                    mp.getCodigo(),
                    mp.estaActivo(),
                    mp.getTipoProducto(),
                    mp.getTipo(),
                    mp.getAncho(),
                    mp.getAlto(),
                    null,
                    null,
                    null,
                    null
            );
        }
        if (p instanceof Merchandising me) {
            return new ProductoDTO(
                    me.getIdProducto(),
                    me.getNombre(),
                    me.getDescripcion(),
                    me.getCodigo(),
                    me.estaActivo(),
                    me.getTipoProducto(),
                    null,
                    null,
                    null,
                    me.getTalla(),
                    me.getColor(),
                    me.getPrecio(),
                    me.getIva()
            );
        }
        throw new IllegalStateException("Subclase de producto no soportada: " + p.getClass().getName());
    }
}
