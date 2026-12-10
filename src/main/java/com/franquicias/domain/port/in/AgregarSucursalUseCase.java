package com.franquicias.domain.port.in;

import com.franquicias.domain.model.Sucursal;
import reactor.core.publisher.Mono;

public interface AgregarSucursalUseCase {
    Mono<Sucursal> agregarSucursal(String franquiciaId, String nombre);
}
