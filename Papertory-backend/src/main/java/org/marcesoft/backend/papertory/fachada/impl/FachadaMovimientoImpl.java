package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.EventoDAO;
import org.marcesoft.backend.papertory.dao.ExistenciaDAO;
import org.marcesoft.backend.papertory.dao.MovimientoDAO;
import org.marcesoft.backend.papertory.dao.UsuarioDAO;
import org.marcesoft.backend.papertory.dto.movimiento.MovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarAjusteMovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarMovimientoDTO;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaMovimiento;
import org.marcesoft.backend.papertory.modelo.Evento;
import org.marcesoft.backend.papertory.modelo.Existencia;
import org.marcesoft.backend.papertory.modelo.ExistenciaStock;
import org.marcesoft.backend.papertory.modelo.Movimiento;
import org.marcesoft.backend.papertory.modelo.Usuario;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de {@link FachadaMovimiento}.
 * <p>
 * Opera obligatoriamente bajo aislamiento {@link Isolation#READ_COMMITTED} y aplica
 * bloqueo pesimista ({@code SELECT ... FOR UPDATE}) sobre la existencia antes de validar
 * el saldo en {@code v_existencia_stock} y persistir el movimiento inmutable.
 */
@Service
@Validated
@PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
public class FachadaMovimientoImpl implements FachadaMovimiento {

    private final MovimientoDAO movimientoDAO;
    private final ExistenciaDAO existenciaDAO;
    private final EventoDAO eventoDAO;
    private final UsuarioDAO usuarioDAO;

    public FachadaMovimientoImpl(MovimientoDAO movimientoDAO,
                                 ExistenciaDAO existenciaDAO,
                                 EventoDAO eventoDAO,
                                 UsuarioDAO usuarioDAO) {
        this.movimientoDAO = movimientoDAO;
        this.existenciaDAO = existenciaDAO;
        this.eventoDAO = eventoDAO;
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MovimientoDTO registrarMovimiento(RegistrarMovimientoDTO dto, Long idUsuario) {
        return ejecutarRegistro(
                dto.idExistencia(),
                dto.idEvento(),
                idUsuario,
                dto.fecha(),
                dto.cantidad(),
                dto.tipo()
        );
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MovimientoDTO registrarAjusteSobreMovimiento(RegistrarAjusteMovimientoDTO dto, Long idUsuario) {
        if (!dto.tipo().esAjuste()) {
            throw new ReglaNegocioExcepcion("movimiento.tipo-ajuste");
        }

        Movimiento original = movimientoDAO.buscarPorId(dto.idMovimientoOriginal())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "movimiento.original-no-encontrado", dto.idMovimientoOriginal()));

        Long idEventoHeredado = original.getEvento() != null ? original.getEvento().getIdEvento() : null;

        return ejecutarRegistro(
                original.getExistencia().getIdExistencia(),
                idEventoHeredado,
                idUsuario,
                dto.fecha(),
                dto.cantidad(),
                dto.tipo()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoDTO obtenerPorId(Long idMovimiento) {
        Movimiento movimiento = movimientoDAO.buscarPorId(idMovimiento)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("movimiento.no-encontrado", idMovimiento));
        return aDTO(movimiento);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoDTO> listarPorExistencia(Long idExistencia) {
        return movimientoDAO.listarPorExistencia(idExistencia).stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoDTO> listarPorEvento(Long idEvento) {
        return movimientoDAO.listarPorEvento(idEvento).stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoDTO> listarPorUsuario(Long idUsuario) {
        return movimientoDAO.listarPorUsuario(idUsuario).stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoDTO> listarTodos() {
        return movimientoDAO.listarTodos().stream().map(this::aDTO).toList();
    }

    private MovimientoDTO ejecutarRegistro(Long idExistencia,
                                           Long idEvento,
                                           Long idUsuario,
                                           LocalDate fechaSolicitada,
                                           Integer cantidad,
                                           TipoMovimiento tipo) {
        if (idUsuario == null) {
            throw new ReglaNegocioExcepcion("movimiento.usuario-obligatorio");
        }

        Usuario usuario = usuarioDAO.buscarPorId(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("usuario.no-encontrado", idUsuario));

        if (!usuario.estaActivo()) {
            throw new ConflictoEstadoExcepcion("movimiento.usuario-inactivo");
        }

        // Bloqueo pesimista (SELECT ... FOR UPDATE) en la misma transacción READ COMMITTED
        Existencia existencia = existenciaDAO.buscarPorIdConBloqueo(idExistencia)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("existencia.no-encontrada", idExistencia));

        Evento evento = null;
        if (idEvento != null) {
            evento = eventoDAO.buscarPorId(idEvento)
                    .orElseThrow(() -> new RecursoNoEncontradoExcepcion("evento.no-encontrado", idEvento));
        }

        LocalDate hoy = LocalDate.now();
        LocalDate fecha = fechaSolicitada != null ? fechaSolicitada : hoy;

        if (fecha.isBefore(existencia.getFechaEntrada())) {
            throw new ReglaNegocioExcepcion("movimiento.fecha-anterior-entrada", fecha, existencia.getFechaEntrada());
        }
        if (fecha.isAfter(hoy)) {
            throw new ReglaNegocioExcepcion("movimiento.fecha-futura");
        }

        if (tipo.esDecremento()) {
            ExistenciaStock stock = existenciaDAO.buscarStockPorId(idExistencia)
                    .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                            "movimiento.stock-no-encontrado", idExistencia));

            if (stock.getCantidadActual() - cantidad < 0) {
                throw new ConflictoEstadoExcepcion("movimiento.saldo-insuficiente",
                        idExistencia, stock.getCantidadActual(), cantidad);
            }
        }

        Movimiento movimiento = new Movimiento(existencia, evento, usuario, fecha, cantidad, tipo);
        try {
            Movimiento guardado = movimientoDAO.insertar(movimiento);
            return aDTO(guardado);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoEstadoExcepcion(ex, "movimiento.integridad", ex.getMostSpecificCause().getMessage());
        }
    }

    private MovimientoDTO aDTO(Movimiento m) {
        Existencia e = m.getExistencia();
        Evento ev = m.getEvento();
        Usuario u = m.getUsuario();
        return new MovimientoDTO(
                m.getIdMovimiento(),
                e.getIdExistencia(),
                e.getProducto().getIdProducto(),
                e.getProducto().getCodigo(),
                ev != null ? ev.getIdEvento() : null,
                ev != null ? ev.getNombre() : null,
                u.getIdUsuario(),
                u.getNombre(),
                m.getFecha(),
                m.getCantidad(),
                m.getTipo()
        );
    }
}
