package org.example.final1.Exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class AdelchanovDiasGlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasGlobalExceptionHandler.class);

    @ExceptionHandler(AdelchanovDiasResourceNotFoundException.class)
    public ResponseEntity<AdelchanovDiasErrorResponse> handleNotFound(AdelchanovDiasResourceNotFoundException ex) {
        logger.error("Resource not found: {}", ex.getMessage());
        AdelchanovDiasErrorResponse error = AdelchanovDiasErrorResponse.builder()
                .status(404)
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(AdelchanovDiasDuplicateResourceException.class)
    public ResponseEntity<AdelchanovDiasErrorResponse> handleDuplicate(AdelchanovDiasDuplicateResourceException ex) {
        logger.error("Duplicate resource: {}", ex.getMessage());
        AdelchanovDiasErrorResponse error = AdelchanovDiasErrorResponse.builder()
                .status(409)
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(AdelchanovDiasFileStorageException.class)
    public ResponseEntity<AdelchanovDiasErrorResponse> handleFileStorage(AdelchanovDiasFileStorageException ex) {
        logger.error("File storage error: {}", ex.getMessage());
        AdelchanovDiasErrorResponse error = AdelchanovDiasErrorResponse.builder()
                .status(500)
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AdelchanovDiasErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        logger.error("Validation failed: {}", errors);
        AdelchanovDiasErrorResponse error = AdelchanovDiasErrorResponse.builder()
                .status(400)
                .message("Validation failed")
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<AdelchanovDiasErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        logger.error("Bad credentials: {}", ex.getMessage());
        AdelchanovDiasErrorResponse error = AdelchanovDiasErrorResponse.builder()
                .status(401)
                .message("Invalid username or password")
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<AdelchanovDiasErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        logger.error("Access denied: {}", ex.getMessage());
        AdelchanovDiasErrorResponse error = AdelchanovDiasErrorResponse.builder()
                .status(403)
                .message("Access denied")
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<AdelchanovDiasErrorResponse> handleGeneral(Exception ex) {
        logger.error("Unexpected error: ", ex);
        AdelchanovDiasErrorResponse error = AdelchanovDiasErrorResponse.builder()
                .status(500)
                .message("Internal server error")
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
