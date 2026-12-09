package com.franquicias.domain.model;

import com.franquicias.domain.exception.ConflictException;
import com.franquicias.domain.exception.NotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Sucursal {

    private final String id;
    private String nombre;
    private final List<Producto> productos;

    public Sucursal(String nombre) {
        this(UUID.randomUUID().toString(), nombre, new ArrayList<>());
    }

    public Sucursal(String id, String nombre, List<Producto> productos) {
        this.id = id;
        this.nombre = Nombre.validar(nombre);
        this.productos = productos == null ? new ArrayList<>() : new ArrayList<>(productos);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Producto> getProductos() {
        return Collections.unmodifiableList(productos);
    }

    void actualizarNombre(String nuevoNombre) {
        this.nombre = Nombre.validar(nuevoNombre);
    }

    public void agregarProducto(Producto producto) {
        validarNombreDisponible(producto.getNombre(), null);
        productos.add(producto);
    }

    public void eliminarProducto(String productoId) {
        productos.remove(buscarProducto(productoId));
    }

    public Producto buscarProducto(String productoId) {
        return productos.stream()
                .filter(p -> p.getId().equals(productoId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("No existe el producto con id " + productoId));
    }

    public void actualizarNombreProducto(String productoId, String nuevoNombre) {
        Producto producto = buscarProducto(productoId);
        String limpio = Nombre.validar(nuevoNombre);
        validarNombreDisponible(limpio, productoId);
        producto.actualizarNombre(limpio);
    }

    public Optional<Producto> productoConMasStock() {
        return productos.stream().max(Comparator.comparingInt(Producto::getStock));
    }

    private void validarNombreDisponible(String nombre, String idQueSeIgnora) {
        boolean repetido = productos.stream()
                .filter(p -> !p.getId().equals(idQueSeIgnora))
                .anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre));
        if (repetido) {
            throw new ConflictException("Ya existe un producto llamado '" + nombre + "' en la sucursal");
        }
    }
}
