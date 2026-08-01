package ec.edu.espe.agrosmart.exception;

import java.time.Instant;

public record ApiError(
        Instant timestamp,
        int status,
        String error,
        ErrorCode code,
        String message,
        String path) {
}
