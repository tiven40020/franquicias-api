package com.franquicias.domain.port.in;

import com.franquicias.domain.model.Sucursal;
import reactor.core.publisher.Mono;

public interface ActualizarNombreSucursalUseCase {
    Mono<Sucursal> actualizarNombreSucursal(String franquiciaId, String sucursalId, String nombre);
}
