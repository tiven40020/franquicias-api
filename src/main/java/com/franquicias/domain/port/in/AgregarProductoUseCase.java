package com.franquicias.domain.port.in;

import com.franquicias.domain.model.Producto;
import reactor.core.publisher.Mono;

public interface AgregarProductoUseCase {
    Mono<Producto> agregarProducto(String franquiciaId, String sucursalId, String nombre, Integer stock);
}
