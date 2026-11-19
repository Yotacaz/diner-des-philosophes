package fr.jee.monitor_service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    // @ExceptionHandler(ProductAlreadyExistException.class)
    // public ResponseEntity<Map<String, String>> handleEntityExists(
    //         ProductAlreadyExistException e) {

    //     return ResponseEntity.status(HttpStatus.CONFLICT)
    //             .body(Map.of("error", e.getMessage()));
    // }

    // @ExceptionHandler(ProductNotFoundException.class)
    // public ResponseEntity<Map<String, String>> handleEntityNotFound(
    //         ProductNotFoundException e) {

    //     return ResponseEntity.status(HttpStatus.NOT_FOUND)
    //             .body(Map.of("error", e.getMessage()));
    // }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleEntityInvalid(
            MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getFieldErrors().forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}
