package com.franquicias.infrastructure.adapter.in.web;

import com.franquicias.domain.port.in.ActualizarNombreProductoUseCase;
import com.franquicias.domain.port.in.ActualizarStockUseCase;
import com.franquicias.domain.port.in.AgregarProductoUseCase;
import com.franquicias.domain.port.in.EliminarProductoUseCase;
import com.franquicias.infrastructure.adapter.in.web.dto.NombreRequest;
import com.franquicias.infrastructure.adapter.in.web.dto.ProductoRequest;
import com.franquicias.infrastructure.adapter.in.web.dto.ProductoResponse;
import com.franquicias.infrastructure.adapter.in.web.dto.StockRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos")
public class ProductoController {

    private final AgregarProductoUseCase agregarProducto;
    private final EliminarProductoUseCase eliminarProducto;
    private final ActualizarStockUseCase actualizarStock;
    private final ActualizarNombreProductoUseCase actualizarNombreProducto;

    public ProductoController(AgregarProductoUseCase agregarProducto,
                              EliminarProductoUseCase eliminarProducto,
                              ActualizarStockUseCase actualizarStock,
                              ActualizarNombreProductoUseCase actualizarNombreProducto) {
        this.agregarProducto = agregarProducto;
        this.eliminarProducto = eliminarProducto;
        this.actualizarStock = actualizarStock;
        this.actualizarNombreProducto = actualizarNombreProducto;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductoResponse> agregar(@PathVariable String franquiciaId,
                                          @PathVariable String sucursalId,
                                          @RequestBody ProductoRequest request) {
        return agregarProducto.agregarProducto(franquiciaId, sucursalId, request.nombre(), request.stock())
                .map(ProductoResponse::desde);
    }

    @DeleteMapping("/{productoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> eliminar(@PathVariable String franquiciaId,
                               @PathVariable String sucursalId,
                               @PathVariable String productoId) {
        return eliminarProducto.eliminarProducto(franquiciaId, sucursalId, productoId);
    }

    @PatchMapping("/{productoId}/stock")
    public Mono<ProductoResponse> actualizarStock(@PathVariable String franquiciaId,
                                                  @PathVariable String sucursalId,
                                                  @PathVariable String productoId,
                                                  @RequestBody StockRequest request) {
        return actualizarStock.actualizarStock(franquiciaId, sucursalId, productoId, request.stock())
                .map(ProductoResponse::desde);
    }

    @PatchMapping("/{productoId}")
    public Mono<ProductoResponse> actualizarNombre(@PathVariable String franquiciaId,
                                                   @PathVariable String sucursalId,
                                                   @PathVariable String productoId,
                                                   @RequestBody NombreRequest request) {
        return actualizarNombreProducto.actualizarNombreProducto(franquiciaId, sucursalId, productoId, request.nombre())
                .map(ProductoResponse::desde);
    }
}