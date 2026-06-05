package ma.dev.gestionuniversite.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<?> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of(
            "error",  ex.getMessage(),
            "code",   404
        ));
    }

    @ExceptionHandler(DeleteNotAllowedException.class)
    public ResponseEntity<?> handleDeleteNotAllowed(DeleteNotAllowedException ex) {
        return ResponseEntity.status(409).body(Map.of(
            "error",  ex.getMessage(),
            "code",   409
        ));
    }

    /** Validation métier — doublon, format invalide, etc. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(400).body(Map.of(
            "error",  ex.getMessage(),
            "code",   400
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handle500(Exception ex, HttpServletRequest request) {
        return ResponseEntity.status(500).body(Map.of(
            "error",   "Erreur interne du serveur",
            "detail",  ex.getMessage() != null ? ex.getMessage() : "",
            "code",    500
        ));
    }
}
