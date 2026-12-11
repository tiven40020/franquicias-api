package com.franquicias.domain.port.in;

import com.franquicias.domain.model.Producto;
import reactor.core.publisher.Mono;

public interface ActualizarNombreProductoUseCase {
    Mono<Producto> actualizarNombreProducto(String franquiciaId, String sucursalId, String productoId, String nombre);
}
