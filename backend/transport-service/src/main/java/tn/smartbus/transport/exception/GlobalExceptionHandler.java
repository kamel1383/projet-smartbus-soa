package tn.smartbus.transport.exception;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
        ResourceNotFoundException exception
    ) {
        return ResponseEntity.status(404).body(
            Map.of("message", exception.getMessage())
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
        MethodArgumentNotValidException exception
    ) {
        var error = exception.getBindingResult().getFieldError();

        String message = error == null
            ? "Invalid request"
            : error.getField() + ": " + error.getDefaultMessage();

        return ResponseEntity.badRequest().body(
            Map.of("message", message)
        );
    }
}