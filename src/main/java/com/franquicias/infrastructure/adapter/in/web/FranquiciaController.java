package com.franquicias.infrastructure.adapter.in.web;

import com.franquicias.domain.port.in.ActualizarNombreFranquiciaUseCase;
import com.franquicias.domain.port.in.ConsultarTopStockUseCase;
import com.franquicias.domain.port.in.CrearFranquiciaUseCase;
import com.franquicias.infrastructure.adapter.in.web.dto.FranquiciaResponse;
import com.franquicias.infrastructure.adapter.in.web.dto.NombreRequest;
import com.franquicias.infrastructure.adapter.in.web.dto.ProductoTopStockResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franquicias")
public class FranquiciaController {

    private final CrearFranquiciaUseCase crearFranquicia;
    private final ActualizarNombreFranquiciaUseCase actualizarNombreFranquicia;
    private final ConsultarTopStockUseCase consultarTopStock;

    public FranquiciaController(CrearFranquiciaUseCase crearFranquicia,
                                ActualizarNombreFranquiciaUseCase actualizarNombreFranquicia,
                                ConsultarTopStockUseCase consultarTopStock) {
        this.crearFranquicia = crearFranquicia;
        this.actualizarNombreFranquicia = actualizarNombreFranquicia;
        this.consultarTopStock = consultarTopStock;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranquiciaResponse> crear(@RequestBody NombreRequest request) {
        return crearFranquicia.crearFranquicia(request.nombre())
                .map(FranquiciaResponse::desde);
    }

    @PatchMapping("/{franquiciaId}")
    public Mono<FranquiciaResponse> actualizarNombre(@PathVariable String franquiciaId,
                                                     @RequestBody NombreRequest request) {
        return actualizarNombreFranquicia.actualizarNombreFranquicia(franquiciaId, request.nombre())
                .map(FranquiciaResponse::desde);
    }

    @GetMapping("/{franquiciaId}/productos/top-stock")
    public Flux<ProductoTopStockResponse> productoConMasStockPorSucursal(@PathVariable String franquiciaId) {
        return consultarTopStock.consultarTopStock(franquiciaId)
                .map(ProductoTopStockResponse::desde);
    }
}