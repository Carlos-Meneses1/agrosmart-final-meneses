package ec.edu.espe.agrosmart.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyString;

class PublicidadServiceTest {

    private AgroSmartAIService aiService;
    private PublicidadService service;

    @BeforeEach
    void setUp() {
        aiService = Mockito.mock(AgroSmartAIService.class);
        service = new PublicidadService(aiService);
    }

    @Test
    void generarPublicidad_cuandoElProveedorResponde_debeEmitirElTextoSinCambios() {
        // Arrange
        String respuesta = "Banano premium listo para abastecer tu supermercado.";
        Mockito.when(aiService.generarPublicidad("Banano", "supermercados mayoristas"))
                .thenReturn(respuesta);

        // Act & Assert
        StepVerifier.create(service.generarPublicidad("Banano", "supermercados mayoristas"))
                .expectNext(respuesta)
                .verifyComplete();
    }

    @Test
    void generarPublicidad_cuandoElProveedorFalla_debeEmitirMensajeDeRespaldo() {
        // Arrange
        Mockito.when(aiService.generarPublicidad(anyString(), anyString()))
                .thenThrow(new RuntimeException("429 Too Many Requests"));

        // Act & Assert
        StepVerifier.create(service.generarPublicidad("Banano", "supermercados mayoristas"))
                .expectNextMatches(texto ->
                        texto.contains("Publicidad no disponible")
                                && texto.contains("RuntimeException"))
                .verifyComplete();
    }
}
