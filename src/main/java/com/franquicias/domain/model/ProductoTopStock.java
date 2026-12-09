package com.franquicias.domain.model;

public record ProductoTopStock(
        String sucursalId,
        String sucursalNombre,
        String productoId,
        String productoNombre,
        int stock) {
}
