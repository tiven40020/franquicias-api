package com.franquicias.infrastructure.adapter.in.web.dto;

import com.franquicias.domain.model.ProductoTopStock;

public record ProductoTopStockResponse(String sucursalId, String sucursalNombre,
                                       String productoId, String productoNombre, int stock) {

    public static ProductoTopStockResponse desde(ProductoTopStock top) {
        return new ProductoTopStockResponse(top.sucursalId(), top.sucursalNombre(),
                top.productoId(), top.productoNombre(), top.stock());
    }
}