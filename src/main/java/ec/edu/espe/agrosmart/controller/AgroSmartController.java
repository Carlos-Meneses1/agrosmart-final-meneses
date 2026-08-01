package ec.edu.espe.agrosmart.controller;

import ec.edu.espe.agrosmart.domain.Producto;
import ec.edu.espe.agrosmart.service.ProductoService;
import ec.edu.espe.agrosmart.service.PublicidadService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@Validated
public class AgroSmartController {

    private final ProductoService productoService;
    private final PublicidadService publicidadService;

    public AgroSmartController(
            ProductoService productoService,
            PublicidadService publicidadService) {

        this.productoService = productoService;
        this.publicidadService = publicidadService;
    }

    @GetMapping(
            value = "/productos",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Producto> obtenerProductos() {
        return productoService.obtenerProductosComercializables();
    }

    @GetMapping(
            value = "/productos/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Producto> buscarProducto(
            @PathVariable("id") Long id) {

        return productoService.buscarPorId(id);
    }

    @GetMapping(
            value = "/agrosmart/publicidad",
            produces = MediaType.TEXT_PLAIN_VALUE)
    public Mono<String> generarPublicidad(
            @RequestParam("producto") @NotBlank String producto,
            @RequestParam("audiencia") @NotBlank String audiencia) {

        return publicidadService.generarPublicidad(
                producto,
                audiencia);
    }
}