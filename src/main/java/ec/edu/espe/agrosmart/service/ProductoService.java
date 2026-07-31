package ec.edu.espe.agrosmart.service;

import ec.edu.espe.agrosmart.domain.Producto;
import ec.edu.espe.agrosmart.domain.ProductoFilters;
import ec.edu.espe.agrosmart.exception.ProductoNoEncontradoException;
import ec.edu.espe.agrosmart.mapper.ProductoMapper;
import ec.edu.espe.agrosmart.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductoService {

    private static final Producto PRODUCTO_GENERICO = new Producto(
            0L,
            "PRODUCTO GENÉRICO",
            "Banano",
            new BigDecimal("1.00"),
            List.of("soporte@agrosmart.ec"));

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public Flux<Producto> obtenerProductosComercializables() {
        // fromCallable difiere la ejecución; findAll() no corre hasta que exista una suscripción.
        return Mono.fromCallable(repository::findAll)
                // JPA/Hibernate usa JDBC bloqueante; boundedElastic evita ocupar el event loop de Netty.
                .subscribeOn(Schedulers.boundedElastic())
                // La consulta entrega una lista materializada y aquí se convierte en un flujo de elementos.
                .flatMapMany(Flux::fromIterable)
                // Se separa la entidad mutable del modelo de dominio inmutable.
                .map(ProductoMapper::toDominio)
                // La transformación funcional crea una nueva instancia; no altera el producto recibido.
                .map(ProductoFilters.A_MAYUSCULAS)
                // Solo pasan precio mayor que cero y al menos un correo de notificación.
                .filter(ProductoFilters.IS_VALID)
                // Se registra cada elemento emitido sin modificarlo.
                .doOnNext(ProductoFilters.LOG_PRODUCTO)
                // Si el filtro elimina todo, se emite un valor de respaldo y el flujo termina normalmente.
                .defaultIfEmpty(PRODUCTO_GENERICO);
    }

    public Mono<Producto> buscarPorId(Long id) {
        return Mono.fromCallable(() -> repository.findById(id))
                // findById también usa JDBC bloqueante, por eso se aísla fuera del event loop.
                .subscribeOn(Schedulers.boundedElastic())
                // Optional.empty se convierte en un Mono vacío sin extraer el valor de forma bloqueante.
                .flatMap(Mono::justOrEmpty)
                .map(ProductoMapper::toDominio)
                // Para un id ausente se reemplaza el Mono vacío por un publisher de error.
                .switchIfEmpty(Mono.error(new ProductoNoEncontradoException(id)));
    }
}
