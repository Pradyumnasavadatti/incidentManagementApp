package com.incident.management.exception;

import com.incident.management.model.ErrorModel;
import org.springframework.boot.micrometer.observation.autoconfigure.ObservationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestControllerAdvice
public class GlobalExceptionHandler{
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorModel> notValidException(MethodArgumentNotValidException exception){
       List<Map<String,String>> errors = exception.getBindingResult()
               .getFieldErrors()
               .stream()
               .map(fe->Map.of("field",fe.getField(),"message", Optional.ofNullable(fe.getDefaultMessage()).orElse("Invalid")))
               .toList();
       ErrorModel errorModel = new ErrorModel("Validation failed", HttpStatus.BAD_REQUEST, errors);
       return ResponseEntity.badRequest().body(errorModel);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorModel> messageNotReadable(HttpMessageNotReadableException exception){
        ErrorModel error = new ErrorModel("Invalid JSON",HttpStatus.BAD_REQUEST,List.of(Map.of("jsonError","Request body is malformed or contains an invalid value")));
        return ResponseEntity.badRequest().body(error);
    }
}
