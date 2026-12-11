package com.franquicias.application.service;

import com.franquicias.domain.exception.ConflictException;
import com.franquicias.domain.exception.NotFoundException;
import com.franquicias.domain.exception.ValidacionException;
import com.franquicias.domain.model.Franquicia;
import com.franquicias.domain.model.Producto;
import com.franquicias.domain.model.Sucursal;
import com.franquicias.domain.port.out.FranquiciaRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranquiciaServiceTest {

    @Mock
    private FranquiciaRepositoryPort repositorio;

    @InjectMocks
    private FranquiciaService servicio;

    private Franquicia frisby;

    @BeforeEach
    void setUp() {
        Sucursal norte = new Sucursal("s1", "Norte", List.of(
                new Producto("p1", "Pollo", 10),
                new Producto("p2", "Papas", 40)));
        frisby = new Franquicia("f1", "Frisby", List.of(norte));
    }

    private void franquiciaExiste() {
        when(repositorio.buscarPorId("f1")).thenReturn(Mono.just(frisby));
    }

    private void guardarDevuelveLoRecibido() {
        when(repositorio.guardar(any())).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    }

    // ---------- crearFranquicia ----------

    @Test
    void creaFranquiciaConNombreLimpio() {
        when(repositorio.existePorNombre("Frisby")).thenReturn(Mono.just(false));
        guardarDevuelveLoRecibido();

        StepVerifier.create(servicio.crearFranquicia("  Frisby  "))
                .assertNext(f -> {
                    assertThat(f.getId()).isNotBlank();
                    assertThat(f.getNombre()).isEqualTo("Frisby");
                })
                .verifyComplete();
    }

    @Test
    void rn04_noCreaFranquiciaConNombreRepetido() {
        when(repositorio.existePorNombre("Frisby")).thenReturn(Mono.just(true));

        StepVerifier.create(servicio.crearFranquicia("Frisby"))
                .verifyError(ConflictException.class);
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void rn01_nombreInvalidoFallaSinConsultarElRepositorio() {
        StepVerifier.create(servicio.crearFranquicia("  "))
                .verifyError(ValidacionException.class);
        verifyNoInteractions(repositorio);
    }

    // ---------- actualizarNombreFranquicia ----------

    @Test
    void renombraFranquicia() {
        franquiciaExiste();
        when(repositorio.existePorNombreExcluyendoId("Frisby Colombia", "f1")).thenReturn(Mono.just(false));
        guardarDevuelveLoRecibido();

        StepVerifier.create(servicio.actualizarNombreFranquicia("f1", "Frisby Colombia"))
                .assertNext(f -> assertThat(f.getNombre()).isEqualTo("Frisby Colombia"))
                .verifyComplete();
    }

    @Test
    void rn06_noRenombraFranquiciaConNombreDeOtra() {
        franquiciaExiste();
        when(repositorio.existePorNombreExcluyendoId("KFC", "f1")).thenReturn(Mono.just(true));

        StepVerifier.create(servicio.actualizarNombreFranquicia("f1", "KFC"))
                .verifyError(ConflictException.class);
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void rn07_franquiciaInexistenteLanzaNotFound() {
        when(repositorio.buscarPorId("x")).thenReturn(Mono.empty());

        StepVerifier.create(servicio.actualizarNombreFranquicia("x", "Nuevo"))
                .verifyError(NotFoundException.class);
        verify(repositorio, never()).existePorNombreExcluyendoId(anyString(), anyString());
    }

    // ---------- Sucursal ----------

    @Test
    void agregaSucursalYDevuelveLaCreada() {
        franquiciaExiste();
        guardarDevuelveLoRecibido();

        StepVerifier.create(servicio.agregarSucursal("f1", "Sur"))
                .assertNext(s -> {
                    assertThat(s.getId()).isNotBlank();
                    assertThat(s.getNombre()).isEqualTo("Sur");
                })
                .verifyComplete();
        assertThat(frisby.getSucursales()).hasSize(2);
    }

    @Test
    void rn05_noAgregaSucursalRepetida() {
        franquiciaExiste();

        StepVerifier.create(servicio.agregarSucursal("f1", "NORTE"))
                .verifyError(ConflictException.class);
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void renombraSucursal() {
        franquiciaExiste();
        guardarDevuelveLoRecibido();

        StepVerifier.create(servicio.actualizarNombreSucursal("f1", "s1", "Norte Plaza"))
                .assertNext(s -> assertThat(s.getNombre()).isEqualTo("Norte Plaza"))
                .verifyComplete();
    }

    // ---------- Producto ----------

    @Test
    void agregaProductoYDevuelveElCreado() {
        franquiciaExiste();
        guardarDevuelveLoRecibido();

        StepVerifier.create(servicio.agregarProducto("f1", "s1", "Gaseosa", 25))
                .assertNext(p -> {
                    assertThat(p.getNombre()).isEqualTo("Gaseosa");
                    assertThat(p.getStock()).isEqualTo(25);
                })
                .verifyComplete();
    }

    @Test
    void rn07_agregarProductoASucursalInexistenteLanzaNotFound() {
        franquiciaExiste();

        StepVerifier.create(servicio.agregarProducto("f1", "no-existe", "Gaseosa", 25))
                .verifyError(NotFoundException.class);
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void rn03_stockNuloEsErrorDeValidacion() {
        franquiciaExiste();

        StepVerifier.create(servicio.agregarProducto("f1", "s1", "Gaseosa", null))
                .verifyError(ValidacionException.class);
    }

    @Test
    void eliminaProducto() {
        franquiciaExiste();
        guardarDevuelveLoRecibido();

        StepVerifier.create(servicio.eliminarProducto("f1", "s1", "p1"))
                .verifyComplete();
        assertThat(frisby.buscarSucursal("s1").getProductos())
                .extracting(Producto::getId).containsExactly("p2");
    }

    @Test
    void actualizaStock() {
        franquiciaExiste();
        guardarDevuelveLoRecibido();

        StepVerifier.create(servicio.actualizarStock("f1", "s1", "p1", 99))
                .assertNext(p -> assertThat(p.getStock()).isEqualTo(99))
                .verifyComplete();
    }

    @Test
    void rn03_noActualizaStockNegativo() {
        franquiciaExiste();

        StepVerifier.create(servicio.actualizarStock("f1", "s1", "p1", -1))
                .verifyError(ValidacionException.class);
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void renombraProducto() {
        franquiciaExiste();
        guardarDevuelveLoRecibido();

        StepVerifier.create(servicio.actualizarNombreProducto("f1", "s1", "p1", "Pollo asado"))
                .assertNext(p -> assertThat(p.getNombre()).isEqualTo("Pollo asado"))
                .verifyComplete();
    }

    // ---------- consultarTopStock ----------

    @Test
    void rn08_consultaElProductoConMasStockPorSucursal() {
        franquiciaExiste();

        StepVerifier.create(servicio.consultarTopStock("f1"))
                .assertNext(top -> {
                    assertThat(top.sucursalNombre()).isEqualTo("Norte");
                    assertThat(top.productoNombre()).isEqualTo("Papas");
                    assertThat(top.stock()).isEqualTo(40);
                })
                .verifyComplete();
    }

    @Test
    void rn07_consultaTopStockDeFranquiciaInexistenteLanzaNotFound() {
        when(repositorio.buscarPorId("x")).thenReturn(Mono.empty());

        StepVerifier.create(servicio.consultarTopStock("x"))
                .verifyError(NotFoundException.class);
    }
}