package com.franquicias.infrastructure.adapter.in.web.dto;

import com.franquicias.domain.model.Sucursal;

import java.util.List;

public record SucursalResponse(String id, String nombre, List<ProductoResponse> productos) {

    public static SucursalResponse desde(Sucursal sucursal) {
        return new SucursalResponse(sucursal.getId(), sucursal.getNombre(),
                sucursal.getProductos().stream().map(ProductoResponse::desde).toList());
    }
}