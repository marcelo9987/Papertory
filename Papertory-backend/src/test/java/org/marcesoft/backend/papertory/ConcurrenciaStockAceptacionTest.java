package org.marcesoft.backend.papertory;

import org.junit.jupiter.api.Test;
import org.marcesoft.backend.papertory.dto.existencia.CrearExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.ExistenciaDTO;
import org.marcesoft.backend.papertory.dto.localizacion.GuardarLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.localizacion.LocalizacionDTO;
import org.marcesoft.backend.papertory.dto.movimiento.MovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarMovimientoDTO;
import org.marcesoft.backend.papertory.dto.producto.GuardarMaterialPromocionalDTO;
import org.marcesoft.backend.papertory.dto.producto.ProductoDTO;
import org.marcesoft.backend.papertory.dto.proveedor.GuardarProveedorDTO;
import org.marcesoft.backend.papertory.dto.proveedor.ProveedorDTO;
import org.marcesoft.backend.papertory.dto.usuario.CrearUsuarioDTO;
import org.marcesoft.backend.papertory.dto.usuario.UsuarioDTO;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.fachada.*;
import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba de aceptación de concurrencia descrita en {@code main.pdf}:
 * con un saldo inicial de 10, dos salidas concurrentes de 7 y 5 no pueden confirmarse
 * simultáneamente; exactamente una debe prosperar y otra fallar, quedando un saldo de 3 o 5.
 */
@SpringBootTest
@ActiveProfiles("test")
class ConcurrenciaStockAceptacionTest {

    @Autowired
    private FachadaUsuario fachadaUsuario;

    @Autowired
    private FachadaProveedor fachadaProveedor;

    @Autowired
    private FachadaLocalizacion fachadaLocalizacion;

    @Autowired
    private FachadaProducto fachadaProducto;

    @Autowired
    private FachadaExistencia fachadaExistencia;

    @Autowired
    private FachadaMovimiento fachadaMovimiento;

    @Test
    @WithMockUser(roles = "ADMIN")
    void dosSalidasConcurrentesDe7Y5SobreSaldo10SoloConfirmanUna() throws Exception {
        String s = UUID.randomUUID().toString().substring(0, 8);
        LocalDate hoy = LocalDate.now();

        UsuarioDTO usuario = fachadaUsuario.crear(new CrearUsuarioDTO(
                "Operador Concurrencia", "conc-" + s + "@fsfe.example", "ContrasenaSegura1!", RolUsuario.OPERADOR));
        ProveedorDTO proveedor = fachadaProveedor.crear(new GuardarProveedorDTO(
                "Proveedor Conc", "prov-" + s + "@imprenta.example", "+34 900 000 000",
                "Calle 1", "España", "VAT" + s));
        LocalizacionDTO localizacion = fachadaLocalizacion.crear(new GuardarLocalizacionDTO(
                "Almacén Conc " + s, "Zona de pruebas"));
        ProductoDTO producto = fachadaProducto.crearMaterialPromocional(new GuardarMaterialPromocionalDTO(
                "Póster GNU", "Póster A2", "CONC-" + s, "poster",
                new BigDecimal("420.00"), new BigDecimal("594.00")));

        ExistenciaDTO existencia = fachadaExistencia.registrarRecepcion(new CrearExistenciaDTO(
                producto.idProducto(), localizacion.idLocalizacion(), proveedor.idProveedor(),
                hoy, null, 10));

        CountDownLatch listas = new CountDownLatch(2);
        CountDownLatch disparo = new CountDownLatch(1);
        ExecutorService executor = new DelegatingSecurityContextExecutorService(Executors.newFixedThreadPool(2));

        try {
            Future<Result> f7 = executor.submit(() -> ejecutarSalida(listas, disparo, existencia.idExistencia(), usuario.idUsuario(), hoy, 7));
            Future<Result> f5 = executor.submit(() -> ejecutarSalida(listas, disparo, existencia.idExistencia(), usuario.idUsuario(), hoy, 5));

            assertThat(listas.await(5, TimeUnit.SECONDS)).isTrue();
            disparo.countDown();

            Result r7 = f7.get(10, TimeUnit.SECONDS);
            Result r5 = f5.get(10, TimeUnit.SECONDS);

            List<Result> resultados = List.of(r7, r5);
            long exitos = resultados.stream().filter(Result::exito).count();
            long fallos = resultados.stream().filter(r -> !r.exito()).count();

            assertThat(exitos).isEqualTo(1);
            assertThat(fallos).isEqualTo(1);
            assertThat(resultados.stream().filter(r -> !r.exito()).findFirst().orElseThrow().error())
                    .isInstanceOf(ConflictoEstadoExcepcion.class);

            ExistenciaDTO finalStock = fachadaExistencia.obtenerPorId(existencia.idExistencia());
            assertThat(finalStock.cantidadActual()).isIn(3L, 5L);
        } finally {
            executor.shutdownNow();
        }
    }

    private Result ejecutarSalida(CountDownLatch listas, CountDownLatch disparo,
                                  Long idExistencia, Long idUsuario, LocalDate hoy, int cantidad) {
        listas.countDown();
        try {
            disparo.await(5, TimeUnit.SECONDS);
            MovimientoDTO mov = fachadaMovimiento.registrarMovimiento(
                    new RegistrarMovimientoDTO(idExistencia, null, hoy, cantidad, TipoMovimiento.SALIDA),
                    idUsuario);
            return new Result(true, mov, null);
        } catch (Throwable ex) {
            return new Result(false, null, ex);
        }
    }

    private record Result(boolean exito, MovimientoDTO movimiento, Throwable error) {
    }
}
