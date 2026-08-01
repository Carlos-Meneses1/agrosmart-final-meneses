package ec.edu.espe.agrosmart.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoFiltersTest {

    @Test
    void isValid_conPrecioPositivoYCorreo_debeRetornarTrue() {
        // Arrange
        Producto producto = producto(new BigDecimal("10.50"), List.of("ventas@agrosmart.ec"));

        // Act
        boolean resultado = ProductoFilters.IS_VALID.test(producto);

        // Assert
        assertTrue(resultado);
    }

    @Test
    void isValid_conPrecioCero_debeRetornarFalse() {
        // Arrange
        Producto producto = producto(BigDecimal.ZERO, List.of("ventas@agrosmart.ec"));

        // Act
        boolean resultado = ProductoFilters.IS_VALID.test(producto);

        // Assert
        assertFalse(resultado);
    }

    @Test
    void isValid_sinCorreos_debeRetornarFalse() {
        // Arrange
        Producto producto = producto(new BigDecimal("10.50"), List.of());

        // Act
        boolean resultado = ProductoFilters.IS_VALID.test(producto);

        // Assert
        assertFalse(resultado);
    }

    @Test
    void aMayusculas_conProductoInmutable_debeCrearOtraInstanciaSinMutarElOriginal() {
        // Arrange
        Producto original = producto(new BigDecimal("10.50"), List.of("ventas@agrosmart.ec"));

        // Act
        Producto transformado = ProductoFilters.A_MAYUSCULAS.apply(original);

        // Assert
        assertNotSame(original, transformado);
        assertEquals("Banano orgánico", original.getNombre());
        assertEquals("BANANO ORGÁNICO", transformado.getNombre());
    }

    private Producto producto(BigDecimal precio, List<String> correos) {
        return new Producto(1L, "Banano orgánico", "Banano", precio, correos);
    }
}
