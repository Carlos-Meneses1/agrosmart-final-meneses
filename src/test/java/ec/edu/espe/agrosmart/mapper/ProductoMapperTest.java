package ec.edu.espe.agrosmart.mapper;

import ec.edu.espe.agrosmart.domain.Producto;
import ec.edu.espe.agrosmart.entity.ProductoEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoMapperTest {

    @Test
    void toDominio_conCorreosSeparadosPorComa_debeCrearListaLimpia() {
        // Arrange
        ProductoEntity entity = entity("uno@agrosmart.ec, dos@agrosmart.ec");
        entity.setIdProducto(8L);

        // Act
        Producto producto = ProductoMapper.toDominio(entity);

        // Assert
        assertEquals(8L, producto.getId());
        assertEquals(2, producto.getCorreosNotificacion().size());
        assertEquals("dos@agrosmart.ec", producto.getCorreosNotificacion().get(1));
    }

    @Test
    void toDominio_conCadenaVacia_debeCrearListaVacia() {
        // Arrange
        ProductoEntity entity = entity("");

        // Act
        Producto producto = ProductoMapper.toDominio(entity);

        // Assert
        assertTrue(producto.getCorreosNotificacion().isEmpty());
    }

    private ProductoEntity entity(String correos) {
        return new ProductoEntity(
                "Banano de prueba",
                new BigDecimal("12.00"),
                100,
                "Banano",
                correos);
    }
}
