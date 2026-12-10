package com.franquicias.infrastructure.adapter.out.mongo;

import com.franquicias.domain.model.Franquicia;
import com.franquicias.domain.port.out.FranquiciaRepositoryPort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;

@Component
public class FranquiciaMongoAdapter implements FranquiciaRepositoryPort {

    private final FranquiciaMongoRepository repositorio;
    private final ReactiveMongoTemplate template;

    public FranquiciaMongoAdapter(FranquiciaMongoRepository repositorio, ReactiveMongoTemplate template) {
        this.repositorio = repositorio;
        this.template = template;
    }

    @Override
    public Mono<Franquicia> guardar(Franquicia franquicia) {
        return repositorio.save(FranquiciaMapper.aDocumento(franquicia))
                .map(FranquiciaMapper::aDominio);
    }

    @Override
    public Mono<Franquicia> buscarPorId(String id) {
        return repositorio.findById(id)
                .map(FranquiciaMapper::aDominio);
    }

    @Override
    public Mono<Boolean> existePorNombre(String nombre) {
        return template.exists(new Query(nombreIgual(nombre)), FranquiciaDocument.class);
    }

    @Override
    public Mono<Boolean> existePorNombreExcluyendoId(String nombre, String id) {
        return template.exists(new Query(nombreIgual(nombre).and("_id").ne(id)), FranquiciaDocument.class);
    }

    // RN-04: igualdad exacta sin distinguir mayúsculas (anclada y escapada)
    private static Criteria nombreIgual(String nombre) {
        return Criteria.where("nombre").regex("^" + Pattern.quote(nombre) + "$", "i");
    }
}