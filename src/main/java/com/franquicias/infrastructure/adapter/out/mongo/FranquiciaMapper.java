package com.franquicias.infrastructure.adapter.out.mongo;

import com.franquicias.domain.model.Franquicia;
import com.franquicias.domain.model.Producto;
import com.franquicias.domain.model.Sucursal;

final class FranquiciaMapper {

    private FranquiciaMapper() {
    }

    static FranquiciaDocument aDocumento(Franquicia f) {
        return new FranquiciaDocument(f.getId(), f.getNombre(),
                f.getSucursales().stream()
                        .map(s -> new SucursalDocument(s.getId(), s.getNombre(),
                                s.getProductos().stream()
                                        .map(p -> new ProductoDocument(p.getId(), p.getNombre(), p.getStock()))
                                        .toList()))
                        .toList());
    }

    static Franquicia aDominio(FranquiciaDocument d) {
        return new Franquicia(d.getId(), d.getNombre(),
                d.getSucursales() == null ? null : d.getSucursales().stream()
                        .map(s -> new Sucursal(s.id(), s.nombre(),
                                s.productos() == null ? null : s.productos().stream()
                                        .map(p -> new Producto(p.id(), p.nombre(), p.stock()))
                                        .toList()))
                        .toList());
    }
}