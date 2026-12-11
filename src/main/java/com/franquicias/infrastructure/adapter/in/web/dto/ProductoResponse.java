package com.franquicias.infrastructure.adapter.in.web.dto;

import com.franquicias.domain.model.Producto;

public record ProductoResponse(String id, String nombre, int stock) {

    public static ProductoResponse desde(Producto producto) {
        return new ProductoResponse(producto.getId(), producto.getNombre(), producto.getStock());
    }
}