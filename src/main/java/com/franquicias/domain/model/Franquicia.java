package com.franquicias.domain.model;

import com.franquicias.domain.exception.ConflictException;
import com.franquicias.domain.exception.NotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Franquicia {

    private final String id;
    private String nombre;
    private final List<Sucursal> sucursales;

    public Franquicia(String nombre) {
        this(UUID.randomUUID().toString(), nombre, new ArrayList<>());
    }

    public Franquicia(String id, String nombre, List<Sucursal> sucursales) {
        this.id = id;
        this.nombre = Nombre.validar(nombre);
        this.sucursales = sucursales == null ? new ArrayList<>() : new ArrayList<>(sucursales);
    }

    public void actualizarNombre(String nuevoNombre) {
        this.nombre = Nombre.validar(nuevoNombre);
    }

    public void agregarSucursal(Sucursal sucursal) {
        boolean repetido = sucursales.stream()
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(sucursal.getNombre()));
        if (repetido) {
            throw new ConflictException("Ya existe una sucursal con el nombre " + sucursal.getNombre());
        }
        sucursales.add(sucursal);
    }

    public void actualizarNombreSucursal(String sucursalId, String nuevoNombre) {
        Sucursal sucursal = buscarSucursal(sucursalId);          // RN-07
        String nombre = Nombre.validar(nuevoNombre);              // RN-01
        boolean repetido = sucursales.stream()
                .filter(s -> !s.getId().equals(sucursalId))
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(nombre));
        if (repetido) {                                           // RN-05, RN-06
            throw new ConflictException("Ya existe una sucursal con el nombre " + nombre);
        }
        sucursal.actualizarNombre(nombre);
    }

    public Sucursal buscarSucursal(String sucursalId) {
        return sucursales.stream()
                .filter(s -> s.getId().equals(sucursalId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Sucursal no encontrada: " + sucursalId));
    }

    public List<ProductoTopStock> productoConMasStock() {
        return sucursales.stream()
                .flatMap(s -> s.productoConMasStock()
                        .map(p -> new ProductoTopStock(s.getId(), s.getNombre(),
                                p.getId(), p.getNombre(), p.getStock()))
                        .stream())
                .toList();
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public List<Sucursal> getSucursales() { return Collections.unmodifiableList(sucursales); }
}