package com.franquicias.domain.port.in;

import com.franquicias.domain.model.Producto;
import reactor.core.publisher.Mono;

public interface ActualizarStockUseCase {
    Mono<Producto> actualizarStock(String franquiciaId, String sucursalId, String productoId, Integer stock);
}
