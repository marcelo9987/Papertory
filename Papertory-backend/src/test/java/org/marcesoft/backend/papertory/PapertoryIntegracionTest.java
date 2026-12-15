package org.marcesoft.backend.papertory;

import org.junit.jupiter.api.Test;
import org.marcesoft.backend.papertory.dto.auth.RespuestaLoginDTO;
import org.marcesoft.backend.papertory.dto.auth.SolicitudLoginDTO;
import org.marcesoft.backend.papertory.dto.evento.EventoDTO;
import org.marcesoft.backend.papertory.dto.evento.GuardarEventoDTO;
import org.marcesoft.backend.papertory.dto.existencia.CrearExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.ExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.RegistrarAperturaDTO;
import org.marcesoft.backend.papertory.dto.localizacion.GuardarLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.localizacion.LocalizacionDTO;
import org.marcesoft.backend.papertory.dto.movimiento.MovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarAjusteMovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarMovimientoDTO;
import org.marcesoft.backend.papertory.dto.producto.GuardarMaterialPromocionalDTO;
import org.marcesoft.backend.papertory.dto.producto.GuardarMerchandisingDTO;
import org.marcesoft.backend.papertory.dto.producto.ProductoDTO;
import org.marcesoft.backend.papertory.dto.proveedor.GuardarProveedorDTO;
import org.marcesoft.backend.papertory.dto.proveedor.ProveedorDTO;
import org.marcesoft.backend.papertory.dto.usuario.CrearUsuarioDTO;
import org.marcesoft.backend.papertory.dto.usuario.UsuarioDTO;
import org.marcesoft.backend.papertory.excepcion.AutenticacionExcepcion;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.marcesoft.backend.papertory.fachada.*;
import org.marcesoft.backend.papertory.modelo.enums.ColorMerchandising;
import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;
import org.marcesoft.backend.papertory.seguridad.JwtServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class PapertoryIntegracionTest {

    @Autowired
    private FachadaAutenticacion fachadaAutenticacion;

    @Autowired
    private FachadaUsuario fachadaUsuario;

    @Autowired
    private FachadaProveedor fachadaProveedor;

    @Autowired
    private FachadaLocalizacion fachadaLocalizacion;

    @Autowired
    private FachadaEvento fachadaEvento;

    @Autowired
    private FachadaProducto fachadaProducto;

    @Autowired
    private FachadaExistencia fachadaExistencia;

    @Autowired
    private FachadaMovimiento fachadaMovimiento;

    @Autowired
    private JwtServicio jwtServicio;

    private String sufijo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void flujoCompletoCatalogoExistenciasMovimientosYAnonimizacion() {
        String s = sufijo();
        LocalDate hoy = LocalDate.now();

        // 1. Usuarios y autenticación JWT
        UsuarioDTO admin = fachadaUsuario.crear(new CrearUsuarioDTO(
                "Admin Prueba", "admin-" + s + "@fsfe.example", "ContrasenaSegura1!", RolUsuario.ADMIN));
        UsuarioDTO operador = fachadaUsuario.crear(new CrearUsuarioDTO(
                "Operador Prueba", "operador-" + s + "@fsfe.example", "ContrasenaSegura2!", RolUsuario.OPERADOR));
        UsuarioDTO sinMovimientos = fachadaUsuario.crear(new CrearUsuarioDTO(
                "Temporal", "temp-" + s + "@fsfe.example", "ContrasenaSegura3!", RolUsuario.OPERADOR));

        RespuestaLoginDTO login = fachadaAutenticacion.autenticar(
                new SolicitudLoginDTO("operador-" + s + "@fsfe.example", "ContrasenaSegura2!"));
        assertThat(login.token()).isNotBlank();
        assertThat(login.rol()).isEqualTo(RolUsuario.OPERADOR);
        assertThat(jwtServicio.esTokenValido(login.token(), operador.correo())).isTrue();
        assertThat(jwtServicio.extraerIdUsuario(login.token())).isEqualTo(operador.idUsuario());

        // Usuario sin movimientos se borra físicamente
        fachadaUsuario.eliminarOAnonimizar(sinMovimientos.idUsuario());
        assertThatThrownBy(() -> fachadaUsuario.obtenerPorId(sinMovimientos.idUsuario()))
                .isInstanceOf(RecursoNoEncontradoExcepcion.class);

        // 2. Catálogo (MaterialPromocional y Merchandising)
        ProductoDTO folleto = fachadaProducto.crearMaterialPromocional(new GuardarMaterialPromocionalDTO(
                "Folleto GNU", "Folleto informativo A5", "MP-" + s, "folleto",
                new BigDecimal("148.00"), new BigDecimal("210.00")));
        assertThat(folleto.tipoProducto()).isEqualTo(TipoProducto.MATERIAL_PROMOCIONAL);

        ProductoDTO camiseta = fachadaProducto.crearMerchandising(new GuardarMerchandisingDTO(
                "Camiseta Libre", "Camiseta algodón orgánico", "ME-" + s, "M",
                ColorMerchandising.AZUL, new BigDecimal("19.95"), new BigDecimal("21.00")));
        assertThat(camiseta.tipoProducto()).isEqualTo(TipoProducto.MERCHANDISING);

        // No se puede actualizar un MaterialPromocional como Merchandising
        assertThatThrownBy(() -> fachadaProducto.actualizarMerchandising(
                folleto.idProducto(),
                new GuardarMerchandisingDTO("Folleto", "Desc", "MP-" + s, null,
                        ColorMerchandising.NEGRO, BigDecimal.TEN, BigDecimal.ZERO)))
                .isInstanceOf(ConflictoEstadoExcepcion.class);

        // 3. Maestros y recepción de existencia
        ProveedorDTO proveedor = fachadaProveedor.crear(new GuardarProveedorDTO(
                "Imprenta Libre", "contacto-" + s + "@imprenta.example", "+34 981 000 000",
                "Rúa Nova 1", "España", "ESB" + s));
        LocalizacionDTO almacen = fachadaLocalizacion.crear(new GuardarLocalizacionDTO(
                "Almacén Central " + s, "Estantería A1"));
        EventoDTO evento = fachadaEvento.crear(new GuardarEventoDTO(
                "FOSDEM " + s, hoy));

        ExistenciaDTO existencia = fachadaExistencia.registrarRecepcion(new CrearExistenciaDTO(
                camiseta.idProducto(), almacen.idLocalizacion(), proveedor.idProveedor(),
                hoy.minusDays(2), null, 20));
        assertThat(existencia.cantidadActual()).isEqualTo(20L);
        assertThat(existencia.fechaApertura()).isNull();

        // Registrar fecha de apertura (solo una vez)
        ExistenciaDTO abierta = fachadaExistencia.registrarApertura(
                existencia.idExistencia(), new RegistrarAperturaDTO(hoy.minusDays(1)));
        assertThat(abierta.fechaApertura()).isEqualTo(hoy.minusDays(1));
        assertThatThrownBy(() -> fachadaExistencia.registrarApertura(
                existencia.idExistencia(), new RegistrarAperturaDTO(hoy)))
                .isInstanceOf(ConflictoEstadoExcepcion.class);

        // 4. Movimientos y vista v_existencia_stock
        MovimientoDTO salida = fachadaMovimiento.registrarMovimiento(
                new RegistrarMovimientoDTO(existencia.idExistencia(), evento.idEvento(), hoy, 8, TipoMovimiento.SALIDA),
                operador.idUsuario());
        fachadaMovimiento.registrarMovimiento(
                new RegistrarMovimientoDTO(existencia.idExistencia(), evento.idEvento(), hoy, 2, TipoMovimiento.DEVOLUCION),
                admin.idUsuario());
        fachadaMovimiento.registrarMovimiento(
                new RegistrarMovimientoDTO(existencia.idExistencia(), null, hoy, 1, TipoMovimiento.PERDIDA),
                operador.idUsuario());

        // Ajuste sobre movimiento con evento hereda el mismo evento
        MovimientoDTO ajuste = fachadaMovimiento.registrarAjusteSobreMovimiento(
                new RegistrarAjusteMovimientoDTO(salida.idMovimiento(), hoy, 3, TipoMovimiento.AJUSTE_ENTRADA),
                admin.idUsuario());
        assertThat(ajuste.idEvento()).isEqualTo(evento.idEvento());

        // Saldo esperado: 20 - 8 + 2 - 1 + 3 = 16
        ExistenciaDTO stockActual = fachadaExistencia.obtenerPorId(existencia.idExistencia());
        assertThat(stockActual.cantidadActual()).isEqualTo(16L);
        assertThat(fachadaExistencia.obtenerStockTotalPorProducto(camiseta.idProducto())).isEqualTo(16L);

        // No se permite stock negativo ni fecha anterior a entrada
        assertThatThrownBy(() -> fachadaMovimiento.registrarMovimiento(
                new RegistrarMovimientoDTO(existencia.idExistencia(), null, hoy, 17, TipoMovimiento.SALIDA),
                operador.idUsuario()))
                .isInstanceOf(ConflictoEstadoExcepcion.class);

        assertThatThrownBy(() -> fachadaMovimiento.registrarMovimiento(
                new RegistrarMovimientoDTO(existencia.idExistencia(), null, hoy.minusDays(5), 1, TipoMovimiento.DEVOLUCION),
                operador.idUsuario()))
                .isInstanceOf(ReglaNegocioExcepcion.class);

        // 5. Anonimización de usuario con historial
        fachadaUsuario.eliminarOAnonimizar(operador.idUsuario());
        UsuarioDTO anonimizado = fachadaUsuario.obtenerPorId(operador.idUsuario());
        assertThat(anonimizado.activo()).isFalse();
        assertThat(anonimizado.nombre()).isEqualTo("Usuario anonimizado " + operador.idUsuario());
        assertThat(anonimizado.correo()).isEqualTo("anonimizado+" + operador.idUsuario() + "@invalid.example");

        // Usuario anonimizado no puede autenticarse ni registrar movimientos
        assertThatThrownBy(() -> fachadaAutenticacion.autenticar(
                new SolicitudLoginDTO(anonimizado.correo(), "ContrasenaSegura2!")))
                .isInstanceOf(AutenticacionExcepcion.class);
        assertThatThrownBy(() -> fachadaMovimiento.registrarMovimiento(
                new RegistrarMovimientoDTO(existencia.idExistencia(), null, hoy, 1, TipoMovimiento.DEVOLUCION),
                operador.idUsuario()))
                .isInstanceOf(ConflictoEstadoExcepcion.class);
    }

    @Test
    @Transactional
    @WithMockUser(roles = "OPERADOR")
    void controlAccesoBasadoEnRolesRechazaOperacionesDeAdminParaOperador() {
        String s = sufijo();
        assertThatThrownBy(() -> fachadaUsuario.crear(new CrearUsuarioDTO(
                "No autorizado", "noauth-" + s + "@fsfe.example", "ContrasenaSegura1!", RolUsuario.OPERADOR)))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> fachadaProducto.crearMaterialPromocional(new GuardarMaterialPromocionalDTO(
                "Pegatina", "Pegatina GNU", "PEG-" + s, "pegatina",
                new BigDecimal("50.00"), new BigDecimal("50.00"))))
                .isInstanceOf(AccessDeniedException.class);
    }
}
