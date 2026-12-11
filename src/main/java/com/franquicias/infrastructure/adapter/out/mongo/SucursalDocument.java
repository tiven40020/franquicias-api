package com.franquicias.infrastructure.adapter.out.mongo;

import java.util.List;

public record SucursalDocument(String id, String nombre, List<ProductoDocument> productos) {
}