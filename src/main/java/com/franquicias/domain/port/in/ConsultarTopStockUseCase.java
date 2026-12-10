package com.franquicias.domain.port.in;

import com.franquicias.domain.model.ProductoTopStock;
import reactor.core.publisher.Flux;

public interface ConsultarTopStockUseCase {
    Flux<ProductoTopStock> consultarTopStock(String franquiciaId);
}
