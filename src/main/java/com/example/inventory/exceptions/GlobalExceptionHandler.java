package com.example.inventory.exceptions;

import com.example.inventory.models.dtos.wrapper.DataRes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpBadRequestException.class)
    public ResponseEntity<DataRes> handleBadRequest(HttpBadRequestException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                DataRes.builder()
                        .status(HttpStatus.BAD_REQUEST)
                        .code(400)
                        .data(ex.getMessage())
                        .build()
        );
    }

    @ExceptionHandler(TokenRefreshException.class)
    public ResponseEntity<DataRes> handleTokenRefreshException(TokenRefreshException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                DataRes.builder()
                        .status(HttpStatus.FORBIDDEN)
                        .code(403)
                        .data(ex.getMessage())
                        .build()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<DataRes> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Use Java Stream API to map field validation errors (no traditional loops or arrays)
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Invalid value",
                        (existing, replacement) -> existing
                ));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                DataRes.builder()
                        .status(HttpStatus.BAD_REQUEST)
                        .code(400)
                        .data(errors)
                        .build()
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<DataRes> handleAuthenticationException(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                DataRes.builder()
                        .status(HttpStatus.UNAUTHORIZED)
                        .code(401)
                        .data(ex.getMessage())
                        .build()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<DataRes> handleAllOtherExceptions(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                DataRes.builder()
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .code(500)
                        .data("Internal Server Error: " + ex.getMessage())
                        .build()
        );
    }
}
