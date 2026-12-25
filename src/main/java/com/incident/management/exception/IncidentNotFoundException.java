package com.incident.management.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class IncidentNotFoundException extends RuntimeException{
    UUID id;
    public IncidentNotFoundException(UUID id){
        super("Invalid Id "+id);
        this.id = id;
    }
}
