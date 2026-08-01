package ec.edu.espe.agrosmart.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<ApiError> manejarProductoNoEncontrado(
            ProductoNoEncontradoException exception,
            ServerWebExchange exchange) {

        HttpStatus status = HttpStatus.NOT_FOUND;
        ApiError body = new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                ErrorCode.PRODUCTO_NO_ENCONTRADO,
                exception.getMessage(),
                exchange.getRequest().getPath().value());

        return ResponseEntity.status(status).body(body);
    }
}
