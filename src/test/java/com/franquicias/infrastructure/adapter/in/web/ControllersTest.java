package com.franquicias.infrastructure.adapter.in.web;

import com.franquicias.application.service.FranquiciaService;
import com.franquicias.domain.exception.ConflictException;
import com.franquicias.domain.exception.NotFoundException;
import com.franquicias.domain.exception.ValidacionException;
import com.franquicias.domain.model.Franquicia;
import com.franquicias.domain.model.Producto;
import com.franquicias.domain.model.ProductoTopStock;
import com.franquicias.domain.model.Sucursal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.Mockito.when;

@WebFluxTest(controllers = {FranquiciaController.class, SucursalController.class, ProductoController.class})
class ControllersTest {

    private static final String PRODUCTOS = "/api/franquicias/f1/sucursales/s1/productos";

    @Autowired
    private WebTestClient cliente;

    @MockitoBean
    private FranquiciaService servicio;

    @Test
    void creaFranquiciaYResponde201() {
        when(servicio.crearFranquicia("Frisby")).thenReturn(Mono.just(new Franquicia("f1", "Frisby", List.of())));

        cliente.post().uri("/api/franquicias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Frisby\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.nombre").isEqualTo("Frisby")
                .jsonPath("$.sucursales").isEmpty();
    }

    @Test
    void validacionResponde400ConMensaje() {
        when(servicio.crearFranquicia(" ")).thenReturn(Mono.error(new ValidacionException("El nombre es obligatorio")));

        cliente.post().uri("/api/franquicias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\" \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.estado").isEqualTo(400)
                .jsonPath("$.mensaje").isEqualTo("El nombre es obligatorio");
    }

    @Test
    void cuerpoAusenteResponde400() {
        cliente.post().uri("/api/franquicias")
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.estado").isEqualTo(400);
    }

    @Test
    void jsonMalformadoResponde400() {
        cliente.post().uri("/api/franquicias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{nombre:")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void conflictoResponde409() {
        when(servicio.crearFranquicia("Frisby")).thenReturn(Mono.error(new ConflictException("Ya existe")));

        cliente.post().uri("/api/franquicias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Frisby\"}")
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.mensaje").isEqualTo("Ya existe");
    }

    @Test
    void renombraFranquicia() {
        when(servicio.actualizarNombreFranquicia("f1", "Frisby Colombia"))
                .thenReturn(Mono.just(new Franquicia("f1", "Frisby Colombia", List.of())));

        cliente.patch().uri("/api/franquicias/f1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Frisby Colombia\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.nombre").isEqualTo("Frisby Colombia");
    }

    @Test
    void consultaTopStock() {
        when(servicio.consultarTopStock("f1")).thenReturn(Flux.just(
                new ProductoTopStock("s1", "Norte", "p2", "Papas", 40),
                new ProductoTopStock("s2", "Sur", "p3", "Gaseosa", 25)));

        cliente.get().uri("/api/franquicias/f1/productos/top-stock")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].sucursalNombre").isEqualTo("Norte")
                .jsonPath("$[0].productoNombre").isEqualTo("Papas")
                .jsonPath("$[0].stock").isEqualTo(40);
    }

    @Test
    void franquiciaInexistenteResponde404() {
        when(servicio.consultarTopStock("x")).thenReturn(Flux.error(new NotFoundException("Franquicia no encontrada: x")));

        cliente.get().uri("/api/franquicias/x/productos/top-stock")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.mensaje").isEqualTo("Franquicia no encontrada: x");
    }

    @Test
    void agregaSucursalYResponde201() {
        when(servicio.agregarSucursal("f1", "Norte")).thenReturn(Mono.just(new Sucursal("s1", "Norte", List.of())));

        cliente.post().uri("/api/franquicias/f1/sucursales")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Norte\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("s1")
                .jsonPath("$.productos").isEmpty();
    }

    @Test
    void renombraSucursal() {
        when(servicio.actualizarNombreSucursal("f1", "s1", "Norte Plaza"))
                .thenReturn(Mono.just(new Sucursal("s1", "Norte Plaza", List.of())));

        cliente.patch().uri("/api/franquicias/f1/sucursales/s1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Norte Plaza\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.nombre").isEqualTo("Norte Plaza");
    }

    @Test
    void agregaProductoYResponde201() {
        when(servicio.agregarProducto("f1", "s1", "Pollo", 10)).thenReturn(Mono.just(new Producto("p1", "Pollo", 10)));

        cliente.post().uri(PRODUCTOS)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Pollo\",\"stock\":10}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("p1")
                .jsonPath("$.stock").isEqualTo(10);
    }

    @Test
    void eliminaProductoYResponde204() {
        when(servicio.eliminarProducto("f1", "s1", "p1")).thenReturn(Mono.empty());

        cliente.delete().uri(PRODUCTOS + "/p1")
                .exchange()
                .expectStatus().isNoContent()
                .expectBody().isEmpty();
    }

    @Test
    void actualizaStock() {
        when(servicio.actualizarStock("f1", "s1", "p1", 99)).thenReturn(Mono.just(new Producto("p1", "Pollo", 99)));

        cliente.patch().uri(PRODUCTOS + "/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"stock\":99}")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.stock").isEqualTo(99);
    }

    @Test
    void stockNoNumericoResponde400() {
        cliente.patch().uri(PRODUCTOS + "/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"stock\":\"muchos\"}")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void renombraProducto() {
        when(servicio.actualizarNombreProducto("f1", "s1", "p1", "Pollo asado"))
                .thenReturn(Mono.just(new Producto("p1", "Pollo asado", 10)));

        cliente.patch().uri(PRODUCTOS + "/p1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Pollo asado\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.nombre").isEqualTo("Pollo asado");
    }
}