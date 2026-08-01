package ec.edu.espe.agrosmart.service;

import ec.edu.espe.agrosmart.domain.Producto;
import ec.edu.espe.agrosmart.entity.ProductoEntity;
import ec.edu.espe.agrosmart.exception.ProductoNoEncontradoException;
import ec.edu.espe.agrosmart.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

class ProductoServiceTest {

    private ProductoRepository repository;
    private ProductoService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ProductoRepository.class);
        service = new ProductoService(repository);
    }

    @Test
    void obtenerProductosComercializables_conTresValidosYDosInvalidos_debeEmitirTres() {
        // Arrange
        Mockito.when(repository.findAll()).thenReturn(datosConTresValidosYDosInvalidos());

        // Act
        Flux<Producto> flujo = service.obtenerProductosComercializables();

        // Assert
        StepVerifier.create(flujo)
                .expectNextCount(3)
                .verifyComplete();
    }

    @Test
    void obtenerProductosComercializables_siTodosSonInvalidos_debeEmitirProductoGenerico() {
        // Arrange
        Mockito.when(repository.findAll()).thenReturn(List.of(
                entity(1L, "Sin precio", BigDecimal.ZERO, "correo@agrosmart.ec"),
                entity(2L, "Sin correo", new BigDecimal("9.50"), "")));

        // Act
        Flux<Producto> flujo = service.obtenerProductosComercializables();

        // Assert
        StepVerifier.create(flujo)
                .expectNextMatches(producto ->
                        producto.getId().equals(0L)
                                && producto.getNombre().equals("PRODUCTO GENÉRICO"))
                .verifyComplete();
    }

    @Test
    void buscarPorId_conIdExistente_debeEmitirElProducto() {
        // Arrange
        ProductoEntity encontrado = entity(
                7L,
                "Banano encontrado",
                new BigDecimal("16.00"),
                "ventas@agrosmart.ec");
        Mockito.when(repository.findById(7L)).thenReturn(Optional.of(encontrado));

        // Act & Assert
        StepVerifier.create(service.buscarPorId(7L))
                .expectNextMatches(producto ->
                        producto.getId().equals(7L)
                                && producto.getNombre().equals("Banano encontrado"))
                .verifyComplete();
    }

    @Test
    void buscarPorId_conIdInexistente_debeTerminarConProductoNoEncontradoException() {
        // Arrange
        Mockito.when(repository.findById(9999L)).thenReturn(Optional.empty());

        // Act & Assert
        StepVerifier.create(service.buscarPorId(9999L))
                .expectError(ProductoNoEncontradoException.class)
                .verify();
    }

    private List<ProductoEntity> datosConTresValidosYDosInvalidos() {
        return List.of(
                entity(1L, "Banano válido uno", new BigDecimal("10.00"), "uno@agrosmart.ec"),
                entity(2L, "Banano válido dos", new BigDecimal("11.00"), "dos@agrosmart.ec"),
                entity(3L, "Banano válido tres", new BigDecimal("12.00"), "tres@agrosmart.ec"),
                entity(4L, "Banano precio cero", BigDecimal.ZERO, "cuatro@agrosmart.ec"),
                entity(5L, "Banano sin correo", new BigDecimal("13.00"), ""));
    }

    private ProductoEntity entity(Long id, String nombre, BigDecimal precio, String correos) {
        ProductoEntity entity = new ProductoEntity(nombre, precio, 100, "Banano", correos);
        entity.setIdProducto(id);
        return entity;
    }
}
