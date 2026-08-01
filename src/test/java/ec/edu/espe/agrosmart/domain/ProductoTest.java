package ec.edu.espe.agrosmart.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductoTest {

    @Test
    void getters_conDatosDelConstructor_debenDevolverLosMismosValores() {
        // Arrange
        List<String> correos = List.of("ventas@agrosmart.ec");
        Producto producto = new Producto(
                1L,
                "Banano orgánico",
                "Banano",
                new BigDecimal("18.75"),
                correos);

        // Act & Assert
        assertEquals(1L, producto.getId());
        assertEquals("Banano orgánico", producto.getNombre());
        assertEquals("Banano", producto.getCategoria());
        assertEquals(new BigDecimal("18.75"), producto.getPrecioUsd());
        assertEquals(correos, producto.getCorreosNotificacion());
    }

    @Test
    void constructor_alMutarLaListaOriginal_noDebeCambiarElEstadoInterno() {
        // Arrange
        List<String> correos = new ArrayList<>();
        correos.add("ventas@agrosmart.ec");
        Producto producto = new Producto(
                1L,
                "Banano orgánico",
                "Banano",
                new BigDecimal("18.75"),
                correos);

        // Act
        correos.add("intruso@mail.com");

        // Assert
        assertEquals(1, producto.getCorreosNotificacion().size());
        assertNotSame(correos, producto.getCorreosNotificacion());
    }

    @Test
    void getCorreosNotificacion_alIntentarModificarLaSalida_debeSerInmodificable() {
        // Arrange
        List<String> correos = new ArrayList<>(List.of("ventas@agrosmart.ec"));
        Producto producto = new Producto(
                1L,
                "Banano orgánico",
                "Banano",
                new BigDecimal("18.75"),
                correos);

        // Act
        List<String> salida = producto.getCorreosNotificacion();

        // Assert
        assertNotSame(correos, salida);
        assertThrows(UnsupportedOperationException.class,
                () -> salida.add("intruso@mail.com"));
        assertEquals(1, producto.getCorreosNotificacion().size());
    }
}
