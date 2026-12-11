package com.franquicias.infrastructure.adapter.in.web.dto;

import com.franquicias.domain.model.Franquicia;

import java.util.List;

public record FranquiciaResponse(String id, String nombre, List<SucursalResponse> sucursales) {

    public static FranquiciaResponse desde(Franquicia franquicia) {
        return new FranquiciaResponse(franquicia.getId(), franquicia.getNombre(),
                franquicia.getSucursales().stream().map(SucursalResponse::desde).toList());
    }
}