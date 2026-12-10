package com.franquicias.infrastructure.adapter.out.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "franquicias")
public class FranquiciaDocument {

    @Id
    private String id;
    private String nombre;
    private List<SucursalDocument> sucursales;

    public FranquiciaDocument() {
    }

    public FranquiciaDocument(String id, String nombre, List<SucursalDocument> sucursales) {
        this.id = id;
        this.nombre = nombre;
        this.sucursales = sucursales;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public List<SucursalDocument> getSucursales() { return sucursales; }
}