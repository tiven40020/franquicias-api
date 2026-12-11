package com.franquicias.infrastructure.adapter.in.web;

import com.franquicias.domain.port.in.ActualizarNombreSucursalUseCase;
import com.franquicias.domain.port.in.AgregarSucursalUseCase;
import com.franquicias.infrastructure.adapter.in.web.dto.NombreRequest;
import com.franquicias.infrastructure.adapter.in.web.dto.SucursalResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franquicias/{franquiciaId}/sucursales")
public class SucursalController {

    private final AgregarSucursalUseCase agregarSucursal;
    private final ActualizarNombreSucursalUseCase actualizarNombreSucursal;

    public SucursalController(AgregarSucursalUseCase agregarSucursal,
                              ActualizarNombreSucursalUseCase actualizarNombreSucursal) {
        this.agregarSucursal = agregarSucursal;
        this.actualizarNombreSucursal = actualizarNombreSucursal;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SucursalResponse> agregar(@PathVariable String franquiciaId,
                                          @RequestBody NombreRequest request) {
        return agregarSucursal.agregarSucursal(franquiciaId, request.nombre())
                .map(SucursalResponse::desde);
    }

    @PatchMapping("/{sucursalId}")
    public Mono<SucursalResponse> actualizarNombre(@PathVariable String franquiciaId,
                                                   @PathVariable String sucursalId,
                                                   @RequestBody NombreRequest request) {
        return actualizarNombreSucursal.actualizarNombreSucursal(franquiciaId, sucursalId, request.nombre())
                .map(SucursalResponse::desde);
    }
}