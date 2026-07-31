package ec.edu.espe.agrosmart.config;

import ec.edu.espe.agrosmart.entity.ProductoEntity;
import ec.edu.espe.agrosmart.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DatosInicialesConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatosInicialesConfig.class);
    private static final String CATEGORIA = "Banano";

    @Bean
    CommandLineRunner sembrarCatalogo(ProductoRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(productosIniciales());
                LOGGER.info("Siembra completada: 5 productos de la categoría {} (3 válidos y 2 inválidos)", CATEGORIA);
            } else {
                LOGGER.info("La tabla ya contiene datos; se omite la siembra para conservar la idempotencia");
            }
        };
    }

    private List<ProductoEntity> productosIniciales() {
        return List.of(
                new ProductoEntity(
                        "Banano orgánico Cavendish",
                        new BigDecimal("18.75"),
                        1200,
                        CATEGORIA,
                        "exportaciones@agrosmart.ec,ventas@agrosmart.ec"),
                new ProductoEntity(
                        "Banano premium de exportación",
                        new BigDecimal("21.40"),
                        950,
                        CATEGORIA,
                        "mayoristas@agrosmart.ec"),
                new ProductoEntity(
                        "Banano baby orgánico",
                        new BigDecimal("24.90"),
                        620,
                        CATEGORIA,
                        "comercial@agrosmart.ec,calidad@agrosmart.ec"),
                new ProductoEntity(
                        "Banano convencional promocional",
                        BigDecimal.ZERO,
                        400,
                        CATEGORIA,
                        "promociones@agrosmart.ec"),
                new ProductoEntity(
                        "Banano maduro para industria",
                        new BigDecimal("15.50"),
                        500,
                        CATEGORIA,
                        "")
        );
    }
}
