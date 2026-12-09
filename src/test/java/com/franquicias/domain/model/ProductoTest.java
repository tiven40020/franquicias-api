package com.franquicias.domain.model;

import com.franquicias.domain.exception.ValidacionException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductoTest {

    @Test
    void creaProductoConIdGenerado() {
        Producto producto = new Producto("Pollo", 10);

        assertThat(producto.getId()).isNotBlank();
        assertThat(producto.getNombre()).isEqualTo("Pollo");
        assertThat(producto.getStock()).isEqualTo(10);
    }

    @Test
    void rn01_recortaLosEspaciosDelNombre() {
        assertThat(new Producto("  Pollo  ", 5).getNombre()).isEqualTo("Pollo");
    }

    @Test
    void rn01_rechazaNombreVacioNuloOMayorA50() {
        assertThatThrownBy(() -> new Producto("   ", 5)).isInstanceOf(ValidacionException.class);
        assertThatThrownBy(() -> new Producto(null, 5)).isInstanceOf(ValidacionException.class);
        assertThatThrownBy(() -> new Producto("a".repeat(51), 5)).isInstanceOf(ValidacionException.class);
        assertThat(new Producto("a".repeat(50), 5).getNombre()).hasSize(50);
    }

    @Test
    void rn03_aceptaStockCero() {
        assertThat(new Producto("Pollo", 0).getStock()).isZero();
    }

    @Test
    void rn03_rechazaStockNegativoONulo() {
        assertThatThrownBy(() -> new Producto("Pollo", -1)).isInstanceOf(ValidacionException.class);
        assertThatThrownBy(() -> new Producto("Pollo", null)).isInstanceOf(ValidacionException.class);
    }

    @Test
    void rn03_actualizaStockYRechazaNegativoSinCambiarElValor() {
        Producto producto = new Producto("Pollo", 10);

        producto.actualizarStock(99);
        assertThat(producto.getStock()).isEqualTo(99);

        assertThatThrownBy(() -> producto.actualizarStock(-5)).isInstanceOf(ValidacionException.class);
        assertThat(producto.getStock()).isEqualTo(99);
    }
}
