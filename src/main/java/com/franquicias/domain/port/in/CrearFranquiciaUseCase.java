package com.franquicias.domain.port.in;

import com.franquicias.domain.model.Franquicia;
import reactor.core.publisher.Mono;

public interface CrearFranquiciaUseCase {
    Mono<Franquicia> crearFranquicia(String nombre);
}
