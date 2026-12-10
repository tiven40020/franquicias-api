package com.franquicias.domain.model;

import com.franquicias.domain.exception.ConflictException;
import com.franquicias.domain.exception.NotFoundException;
import com.franquicias.domain.exception.ValidacionException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;

class FranquiciaTest {

    @Test
    void creaFranquiciaSinSucursales() {
        Franquicia franquicia = new Franquicia("  Frisby  ");

        assertThat(franquicia.getId()).isNotBlank();
        assertThat(franquicia.getNombre()).isEqualTo("Frisby");
        assertThat(franquicia.getSucursales()).isEmpty();
    }

    @Test
    void rn01_rechazaNombreVacioOMayorA50() {
        assertThatThrownBy(() -> new Franquicia(" ")).isInstanceOf(ValidacionException.class);
        assertThatThrownBy(() -> new Franquicia("a".repeat(51))).isInstanceOf(ValidacionException.class);
    }

    @Test
    void rn06_actualizaNombre() {
        Franquicia franquicia = new Franquicia("Frisby");

        franquicia.actualizarNombre("Frisby Colombia");

        assertThat(franquicia.getNombre()).isEqualTo("Frisby Colombia");
        assertThatThrownBy(() -> franquicia.actualizarNombre("")).isInstanceOf(ValidacionException.class);
    }

    @Test
    void laListaDeSucursalesNoSePuedeModificarDesdeAfuera() {
        Franquicia franquicia = new Franquicia("Frisby");

        assertThatThrownBy(() -> franquicia.getSucursales().add(new Sucursal("Norte")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void agregaSucursal() {
        Franquicia franquicia = new Franquicia("Frisby");

        franquicia.agregarSucursal(new Sucursal("Armenia Centro"));

        assertThat(franquicia.getSucursales()).extracting(Sucursal::getNombre).containsExactly("Armenia Centro");
    }

    @Test
    void rn05_rechazaSucursalConNombreRepetidoSinDistinguirMayusculas() {
        Franquicia franquicia = new Franquicia("Frisby");
        franquicia.agregarSucursal(new Sucursal("Norte"));

        assertThatThrownBy(() -> franquicia.agregarSucursal(new Sucursal("NORTE")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rn07_sucursalInexistenteLanzaNotFound() {
        assertThatThrownBy(() -> new Franquicia("Frisby").buscarSucursal("no-existe"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void rn08_devuelveUnProductoPorSucursalYOmiteLasVacias() {
        Sucursal norte = new Sucursal("Norte");
        norte.agregarProducto(new Producto("Pollo", 10));
        norte.agregarProducto(new Producto("Papas", 40));
        Sucursal sur = new Sucursal("Sur");
        sur.agregarProducto(new Producto("Gaseosa", 25));
        Sucursal vacia = new Sucursal("Vacía");
        Franquicia franquicia = new Franquicia("f1", "Frisby", List.of(norte, sur, vacia));

        assertThat(franquicia.productoConMasStock())
                .extracting(ProductoTopStock::sucursalNombre, ProductoTopStock::productoNombre, ProductoTopStock::stock)
                .containsExactly(tuple("Norte", "Papas", 40), tuple("Sur", "Gaseosa", 25));
    }

    @Test
    void rn08_enEmpateDevuelveUnSoloProducto() {
        Sucursal norte = new Sucursal("Norte");
        norte.agregarProducto(new Producto("Pollo", 30));
        norte.agregarProducto(new Producto("Papas", 30));
        Franquicia franquicia = new Franquicia("f1", "Frisby", List.of(norte));

        assertThat(franquicia.productoConMasStock()).singleElement()
                .extracting(ProductoTopStock::stock).isEqualTo(30);
    }

    @Test
    void rn05_renombrarSucursalConNombreDeOtraLanzaConflicto() {
        Franquicia franquicia = new Franquicia("Frisby");
        Sucursal centro = new Sucursal("Centro");
        franquicia.agregarSucursal(centro);
        franquicia.agregarSucursal(new Sucursal("Norte"));

        assertThatThrownBy(() -> franquicia.actualizarNombreSucursal(centro.getId(), "norte"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rn06_renombrarSucursalConSuMismoNombreNoEsConflicto() {
        Franquicia franquicia = new Franquicia("Frisby");
        Sucursal centro = new Sucursal("Centro");
        franquicia.agregarSucursal(centro);

        franquicia.actualizarNombreSucursal(centro.getId(), "CENTRO");

        assertThat(centro.getNombre()).isEqualTo("CENTRO");
    }
}
