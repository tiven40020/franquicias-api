package com.franquicias.domain.port.in;

import reactor.core.publisher.Mono;

public interface EliminarProductoUseCase {
    Mono<Void> eliminarProducto(String franquiciaId, String sucursalId, String productoId);
}
