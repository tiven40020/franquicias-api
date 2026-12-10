package com.franquicias.domain.port.in;

import com.franquicias.domain.model.Franquicia;
import reactor.core.publisher.Mono;

public interface ActualizarNombreFranquiciaUseCase {
    Mono<Franquicia> actualizarNombreFranquicia(String franquiciaId, String nombre);
}