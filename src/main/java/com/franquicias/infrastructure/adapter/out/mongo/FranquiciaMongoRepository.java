package com.franquicias.infrastructure.adapter.out.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

interface FranquiciaMongoRepository extends ReactiveMongoRepository<FranquiciaDocument, String> {
}