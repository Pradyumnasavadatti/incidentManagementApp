package com.incident.management.exception;

import com.incident.management.model.ErrorModel;
import org.springframework.boot.micrometer.observation.autoconfigure.ObservationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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
               .map(fe->
                       Map.of("field",fe.getField(),
                               "message",
                               fe.isBindingFailure() ?
                                       "Invalid value for '"+fe.getField()+"'" :
                                       Optional.ofNullable(fe.getDefaultMessage()).orElse("Invalid")))
               .toList();
       ErrorModel errorModel = new ErrorModel("Validation failed", HttpStatus.BAD_REQUEST.value(), errors);
       return ResponseEntity.badRequest().body(errorModel);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorModel> messageNotReadable(HttpMessageNotReadableException exception){
        ErrorModel error = new ErrorModel("Invalid JSON",HttpStatus.BAD_REQUEST.value(),List.of(Map.of("message","Request body is malformed or contains an invalid value")));
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(IncidentNotFoundException.class)
    public ResponseEntity<ErrorModel> incidentNotFound(IncidentNotFoundException exception){
        ErrorModel error = new ErrorModel("Incident Not found",HttpStatus.NOT_FOUND.value(),List.of(Map.of("message","Incident with provided Id "+exception.id+ "is not found")));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorModel> invalidId(MethodArgumentTypeMismatchException exception){
        ErrorModel error = new ErrorModel(exception.getName() +" ", HttpStatus.BAD_REQUEST.value(),List.of(Map.of("message","Invalid Id sent")));
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<ErrorModel> invalidStatustransition(InvalidStatusTransitionException exception){
        ErrorModel error = new ErrorModel("Invalid Status Transition",HttpStatus.CONFLICT.value(),List.of(Map.of("message","Illegal move, you can't transit from"+exception.currentStatus+" to "+exception.newStatus)));
        return ResponseEntity.status(409).body(error);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorModel> parallelWriteException(ObjectOptimisticLockingFailureException exception){
        ErrorModel error = new ErrorModel("Incident Changed", HttpStatus.CONFLICT.value(), List.of(Map.of("message","This incident was changed by someone else. Reload and try again.")));
        return ResponseEntity.status(409).body(error);
    }
}
