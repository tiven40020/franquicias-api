package com.franquicias.application.service;

import com.franquicias.domain.exception.ConflictException;
import com.franquicias.domain.exception.NotFoundException;
import com.franquicias.domain.model.Franquicia;
import com.franquicias.domain.model.Producto;
import com.franquicias.domain.model.ProductoTopStock;
import com.franquicias.domain.model.Sucursal;
import com.franquicias.domain.port.in.ActualizarNombreFranquiciaUseCase;
import com.franquicias.domain.port.in.ActualizarNombreProductoUseCase;
import com.franquicias.domain.port.in.ActualizarNombreSucursalUseCase;
import com.franquicias.domain.port.in.ActualizarStockUseCase;
import com.franquicias.domain.port.in.AgregarProductoUseCase;
import com.franquicias.domain.port.in.AgregarSucursalUseCase;
import com.franquicias.domain.port.in.ConsultarTopStockUseCase;
import com.franquicias.domain.port.in.CrearFranquiciaUseCase;
import com.franquicias.domain.port.in.EliminarProductoUseCase;
import com.franquicias.domain.port.out.FranquiciaRepositoryPort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class FranquiciaService implements
        CrearFranquiciaUseCase,
        ActualizarNombreFranquiciaUseCase,
        AgregarSucursalUseCase,
        ActualizarNombreSucursalUseCase,
        AgregarProductoUseCase,
        EliminarProductoUseCase,
        ActualizarStockUseCase,
        ActualizarNombreProductoUseCase,
        ConsultarTopStockUseCase {

    private final FranquiciaRepositoryPort repositorio;

    public FranquiciaService(FranquiciaRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    // ---------- Franquicia ----------

    @Override
    public Mono<Franquicia> crearFranquicia(String nombre) {
        return Mono.fromCallable(() -> new Franquicia(nombre))                       // RN-01
                .flatMap(nueva -> exigirNombreLibre(repositorio.existePorNombre(nueva.getNombre()), nueva.getNombre())
                        .then(Mono.defer(() -> repositorio.guardar(nueva))));          // RN-04
    }

    @Override
    public Mono<Franquicia> actualizarNombreFranquicia(String franquiciaId, String nombre) {
        return buscarFranquicia(franquiciaId)                                          // RN-07
                .flatMap(franquicia -> {
                    franquicia.actualizarNombre(nombre);                               // RN-01
                    return exigirNombreLibre(
                            repositorio.existePorNombreExcluyendoId(franquicia.getNombre(), franquicia.getId()),
                            franquicia.getNombre())                                    // RN-04, RN-06
                            .then(Mono.defer(() -> repositorio.guardar(franquicia)));
                });
    }

    // ---------- Sucursal ----------

    @Override
    public Mono<Sucursal> agregarSucursal(String franquiciaId, String nombre) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    Sucursal nueva = new Sucursal(nombre);
                    franquicia.agregarSucursal(nueva);                                 // RN-05
                    return repositorio.guardar(franquicia)
                            .map(guardada -> guardada.buscarSucursal(nueva.getId()));
                });
    }

    @Override
    public Mono<Sucursal> actualizarNombreSucursal(String franquiciaId, String sucursalId, String nombre) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    franquicia.actualizarNombreSucursal(sucursalId, nombre);           // RN-05, RN-06, RN-07
                    return repositorio.guardar(franquicia)
                            .map(guardada -> guardada.buscarSucursal(sucursalId));
                });
    }

    // ---------- Producto ----------

    @Override
    public Mono<Producto> agregarProducto(String franquiciaId, String sucursalId, String nombre, Integer stock) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    Sucursal sucursal = franquicia.buscarSucursal(sucursalId);         // RN-07
                    Producto nuevo = new Producto(nombre, stock);                      // RN-01, RN-03
                    sucursal.agregarProducto(nuevo);                                   // RN-05
                    return repositorio.guardar(franquicia)
                            .map(guardada -> productoDe(guardada, sucursalId, nuevo.getId()));
                });
    }

    @Override
    public Mono<Void> eliminarProducto(String franquiciaId, String sucursalId, String productoId) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    franquicia.buscarSucursal(sucursalId).eliminarProducto(productoId); // RN-07
                    return repositorio.guardar(franquicia);
                })
                .then();
    }

    @Override
    public Mono<Producto> actualizarStock(String franquiciaId, String sucursalId, String productoId, Integer stock) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    productoDe(franquicia, sucursalId, productoId).actualizarStock(stock); // RN-03, RN-07
                    return repositorio.guardar(franquicia)
                            .map(guardada -> productoDe(guardada, sucursalId, productoId));
                });
    }

    @Override
    public Mono<Producto> actualizarNombreProducto(String franquiciaId, String sucursalId, String productoId, String nombre) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    franquicia.buscarSucursal(sucursalId)
                            .actualizarNombreProducto(productoId, nombre);             // RN-05, RN-06, RN-07
                    return repositorio.guardar(franquicia)
                            .map(guardada -> productoDe(guardada, sucursalId, productoId));
                });
    }

    // ---------- Consulta ----------

    @Override
    public Flux<ProductoTopStock> consultarTopStock(String franquiciaId) {
        return buscarFranquicia(franquiciaId)
                .flatMapIterable(Franquicia::productoConMasStock);                     // RN-08
    }

    // ---------- Auxiliares ----------

    private Mono<Franquicia> buscarFranquicia(String franquiciaId) {
        return repositorio.buscarPorId(franquiciaId)
                .switchIfEmpty(Mono.error(() -> new NotFoundException("Franquicia no encontrada: " + franquiciaId)));
    }

    private Mono<Void> exigirNombreLibre(Mono<Boolean> existe, String nombre) {
        return existe.flatMap(repetido -> repetido
                ? Mono.<Void>error(new ConflictException("Ya existe una franquicia con el nombre " + nombre))
                : Mono.<Void>empty());
    }

    private static Producto productoDe(Franquicia franquicia, String sucursalId, String productoId) {
        return franquicia.buscarSucursal(sucursalId).buscarProducto(productoId);
    }
}