package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.ProveedorDAO;
import org.marcesoft.backend.papertory.dto.proveedor.GuardarProveedorDTO;
import org.marcesoft.backend.papertory.dto.proveedor.ProveedorDTO;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaProveedor;
import org.marcesoft.backend.papertory.modelo.Proveedor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Implementación de {@link FachadaProveedor}.
 */
@Service
@Validated
public class FachadaProveedorImpl implements FachadaProveedor {

    private final ProveedorDAO proveedorDAO;

    public FachadaProveedorImpl(ProveedorDAO proveedorDAO) {
        this.proveedorDAO = proveedorDAO;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProveedorDTO crear(GuardarProveedorDTO dto) {
        String vatid = dto.vatid().trim();
        if (proveedorDAO.existePorVatid(vatid)) {
            throw new ConflictoEstadoExcepcion("Ya existe un proveedor con el VAT ID: " + vatid);
        }

        Proveedor proveedor = new Proveedor(
                dto.nombre().trim(),
                dto.email().trim(),
                dto.telefono().trim(),
                dto.direccion().trim(),
                dto.pais().trim(),
                vatid
        );
        return aDTO(proveedorDAO.guardar(proveedor));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ProveedorDTO obtenerPorId(Long idProveedor) {
        return aDTO(buscarEntidad(idProveedor));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ProveedorDTO obtenerPorVatid(String vatid) {
        Proveedor proveedor = proveedorDAO.buscarPorVatid(vatid.trim())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Proveedor no encontrado con VAT ID: " + vatid));
        return aDTO(proveedor);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public List<ProveedorDTO> listarTodos() {
        return proveedorDAO.listarTodos().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProveedorDTO actualizar(Long idProveedor, GuardarProveedorDTO dto) {
        Proveedor proveedor = buscarEntidad(idProveedor);
        String vatid = dto.vatid().trim();

        if (proveedorDAO.existePorVatidExcluyendoId(vatid, idProveedor)) {
            throw new ConflictoEstadoExcepcion("Ya existe otro proveedor con el VAT ID: " + vatid);
        }

        proveedor.setNombre(dto.nombre().trim());
        proveedor.setEmail(dto.email().trim());
        proveedor.setTelefono(dto.telefono().trim());
        proveedor.setDireccion(dto.direccion().trim());
        proveedor.setPais(dto.pais().trim());
        proveedor.setVatid(vatid);

        return aDTO(proveedorDAO.guardar(proveedor));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(Long idProveedor) {
        Proveedor proveedor = buscarEntidad(idProveedor);
        if (proveedorDAO.tieneExistencias(idProveedor)) {
            throw new ConflictoEstadoExcepcion(
                    "No se puede eliminar el proveedor porque tiene existencias asociadas");
        }
        proveedorDAO.eliminar(proveedor);
    }

    private Proveedor buscarEntidad(Long idProveedor) {
        return proveedorDAO.buscarPorId(idProveedor)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Proveedor no encontrado con id: " + idProveedor));
    }

    private ProveedorDTO aDTO(Proveedor p) {
        return new ProveedorDTO(
                p.getIdProveedor(),
                p.getNombre(),
                p.getEmail(),
                p.getTelefono(),
                p.getDireccion(),
                p.getPais(),
                p.getVatid()
        );
    }
}
