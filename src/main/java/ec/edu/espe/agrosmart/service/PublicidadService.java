package ec.edu.espe.agrosmart.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;

@Service
public class PublicidadService {

    private static final Duration TIEMPO_MAXIMO = Duration.ofSeconds(30);

    private final AgroSmartAIService aiService;

    public PublicidadService(AgroSmartAIService aiService) {
        this.aiService = aiService;
    }

    public Mono<String> generarPublicidad(String producto, String audiencia) {
        return Mono.fromCallable(() -> aiService.generarPublicidad(producto, audiencia))
                // La llamada HTTP del proveedor puede bloquear; se ejecuta fuera del event loop.
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(TIEMPO_MAXIMO)
                // Un fallo de red, cuota o timeout se transforma en una respuesta utilizable.
                .onErrorResume(error -> Mono.just(
                        "Publicidad no disponible en este momento ("
                                + error.getClass().getSimpleName() + ")"));
    }
}
