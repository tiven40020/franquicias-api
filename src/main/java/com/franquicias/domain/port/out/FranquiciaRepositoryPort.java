package com.franquicias.domain.port.out;

import com.franquicias.domain.model.Franquicia;
import reactor.core.publisher.Mono;

public interface FranquiciaRepositoryPort {

    /** Crea o actualiza la franquicia completa, con sus sucursales y productos. */
    Mono<Franquicia> guardar(Franquicia franquicia);

    /** Devuelve vacío si no existe. */
    Mono<Franquicia> buscarPorId(String id);

    /** RN-04: compara sin distinguir mayúsculas. */
    Mono<Boolean> existePorNombre(String nombre);

    /** RN-04/RN-06: igual que existePorNombre, pero ignora la franquicia con este id (para renombrar). */
    Mono<Boolean> existePorNombreExcluyendoId(String nombre, String id);
}