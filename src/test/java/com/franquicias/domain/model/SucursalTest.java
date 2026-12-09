package com.franquicias.domain.model;

import com.franquicias.domain.exception.ConflictException;
import com.franquicias.domain.exception.NotFoundException;
import com.franquicias.domain.exception.ValidacionException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SucursalTest {

    @Test
    void creaSucursalSinProductos() {
        Sucursal sucursal = new Sucursal(" Norte ");

        assertThat(sucursal.getId()).isNotBlank();
        assertThat(sucursal.getNombre()).isEqualTo("Norte");
        assertThat(sucursal.getProductos()).isEmpty();
    }

    @Test
    void rn01_rechazaNombreVacio() {
        assertThatThrownBy(() -> new Sucursal("")).isInstanceOf(ValidacionException.class);
    }

    @Test
    void agregaYEliminaProductos() {
        Sucursal sucursal = new Sucursal("Norte");
        Producto pollo = new Producto("Pollo", 10);

        sucursal.agregarProducto(pollo);
        assertThat(sucursal.getProductos()).containsExactly(pollo);

        sucursal.eliminarProducto(pollo.getId());
        assertThat(sucursal.getProductos()).isEmpty();
    }

    @Test
    void laListaDeProductosNoSePuedeModificarDesdeAfuera() {
        Sucursal sucursal = new Sucursal("Norte");

        assertThatThrownBy(() -> sucursal.getProductos().add(new Producto("Pollo", 1)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rn05_rechazaProductoConNombreRepetidoSinDistinguirMayusculas() {
        Sucursal sucursal = new Sucursal("Norte");
        sucursal.agregarProducto(new Producto("Pollo", 10));

        assertThatThrownBy(() -> sucursal.agregarProducto(new Producto("POLLO", 3)))
                .isInstanceOf(ConflictException.class);
        assertThat(sucursal.getProductos()).hasSize(1);
    }

    @Test
    void rn06_renombraProducto() {
        Sucursal sucursal = new Sucursal("Norte");
        Producto pollo = new Producto("Pollo", 10);
        sucursal.agregarProducto(pollo);

        sucursal.actualizarNombreProducto(pollo.getId(), " Pollo asado ");

        assertThat(sucursal.buscarProducto(pollo.getId()).getNombre()).isEqualTo("Pollo asado");
    }

    @Test
    void rn06_renombrarProductoConElNombreDeOtroLanzaConflicto() {
        Sucursal sucursal = new Sucursal("Norte");
        Producto pollo = new Producto("Pollo", 10);
        sucursal.agregarProducto(pollo);
        sucursal.agregarProducto(new Producto("Papas", 1));

        assertThatThrownBy(() -> sucursal.actualizarNombreProducto(pollo.getId(), "papas"))
                .isInstanceOf(ConflictException.class);
        assertThat(pollo.getNombre()).isEqualTo("Pollo");
    }

    @Test
    void rn06_renombrarProductoConSuMismoNombreEsValido() {
        Sucursal sucursal = new Sucursal("Norte");
        Producto pollo = new Producto("Pollo", 10);
        sucursal.agregarProducto(pollo);

        sucursal.actualizarNombreProducto(pollo.getId(), "POLLO");

        assertThat(pollo.getNombre()).isEqualTo("POLLO");
    }

    @Test
    void rn07_productoInexistenteLanzaNotFound() {
        Sucursal sucursal = new Sucursal("Norte");

        assertThatThrownBy(() -> sucursal.buscarProducto("x")).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> sucursal.eliminarProducto("x")).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> sucursal.actualizarNombreProducto("x", "Nuevo")).isInstanceOf(NotFoundException.class);
    }

    @Test
    void rn08_devuelveElProductoConMasStock() {
        Sucursal sucursal = new Sucursal("Norte");
        sucursal.agregarProducto(new Producto("Pollo", 10));
        sucursal.agregarProducto(new Producto("Papas", 40));
        sucursal.agregarProducto(new Producto("Gaseosa", 25));

        assertThat(sucursal.productoConMasStock()).get().extracting(Producto::getNombre).isEqualTo("Papas");
    }

    @Test
    void rn08_sucursalSinProductosNoTieneProductoConMasStock() {
        assertThat(new Sucursal("Norte").productoConMasStock()).isEmpty();
    }
}
