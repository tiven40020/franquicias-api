package com.franquicias.domain.model;

import com.franquicias.domain.exception.ValidacionException;

import java.util.UUID;

public class Producto {

    private final String id;
    private String nombre;
    private int stock;

    public Producto(String nombre, Integer stock) {
        this(UUID.randomUUID().toString(), nombre, stock);
    }

    public Producto(String id, String nombre, Integer stock) {
        this.id = id;
        this.nombre = Nombre.validar(nombre);
        this.stock = validarStock(stock);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getStock() {
        return stock;
    }

    void actualizarNombre(String nuevoNombre) {
        this.nombre = Nombre.validar(nuevoNombre);
    }

    public void actualizarStock(Integer nuevoStock) {
        this.stock = validarStock(nuevoStock);
    }

    private static int validarStock(Integer stock) {
        if (stock == null) {
            throw new ValidacionException("El stock es obligatorio");
        }
        if (stock < 0) {
            throw new ValidacionException("El stock no puede ser negativo");
        }
        return stock;
    }
}
