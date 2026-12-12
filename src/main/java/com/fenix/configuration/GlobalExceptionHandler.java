package com.fenix.configuration;

import com.fenix.models.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorResponse> estado(ResponseStatusException ex,HttpServletRequest req) {
        return error(HttpStatus.valueOf(ex.getStatusCode().value()), ex.getReason(), req);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> campos(MethodArgumentNotValidException ex,HttpServletRequest req) {
        var mensaje = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField()+": "+e.getDefaultMessage()).collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST,mensaje,req);
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class, ConstraintViolationException.class})
    ResponseEntity<ErrorResponse> entrada(Exception ex,HttpServletRequest req) {
        return error(HttpStatus.BAD_REQUEST,"Datos de entrada inválidos o incompletos.",req);
    }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErrorResponse> autenticacion(HttpServletRequest req) {
        return error(HttpStatus.UNAUTHORIZED,"Credenciales inválidas o cuenta inactiva.",req);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> conflicto(HttpServletRequest req) {
        return error(HttpStatus.CONFLICT,"El registro entra en conflicto con los datos existentes.",req);
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> interno(Exception ex,HttpServletRequest req) {
        log.error("Error al procesar {}",req.getRequestURI(),ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR,"No se pudo completar la operación.",req);
    }
    private ResponseEntity<ErrorResponse> error(HttpStatus status,String mensaje,HttpServletRequest req) {
        return ResponseEntity.status(status).body(new ErrorResponse(LocalDateTime.now(),status.value(),status.getReasonPhrase(),mensaje,req.getRequestURI()));
    }
}
