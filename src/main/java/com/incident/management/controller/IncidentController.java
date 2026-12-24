package com.incident.management.controller;

import com.incident.management.entity.Incident;
import com.incident.management.model.IncidentResponse;
import com.incident.management.model.IncidentRequest;
import com.incident.management.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service){
        this.service = service;
    }


    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(@Valid @RequestBody IncidentRequest incident){
        Incident incident1 = service.create(incident);
        IncidentResponse incidentResponse = IncidentResponse.from(incident1);
        return ResponseEntity.status(HttpStatus.CREATED).body(incidentResponse);
    }
}