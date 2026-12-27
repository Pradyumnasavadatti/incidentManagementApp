package com.incident.management.controller;

import com.incident.management.entity.Incident;
import com.incident.management.model.*;
import com.incident.management.service.IncidentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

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

    @GetMapping("/{Id}")
    public ResponseEntity<IncidentResponse> getIncident(@PathVariable UUID Id){
        Incident incident = service.get(Id);
        IncidentResponse incidentResponse = IncidentResponse.from(incident);
        return ResponseEntity.status(HttpStatus.OK).body(incidentResponse);
    }

    @GetMapping
    public ResponseEntity<PageResponse<IncidentSummary>> getFilteredIncidents(@Valid FilterOptions filters){
        return ResponseEntity.status(HttpStatus.OK).body(service.getFilteredIncidents(filters));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<IncidentResponse> updateStatus(@PathVariable UUID id, @Valid @RequestBody UpdateStatusRequest newStatus){
        return ResponseEntity.ok(IncidentResponse.from(service.updateStatus(id, newStatus)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<IncidentResponse> updateIncident(@PathVariable UUID id,@Valid @RequestBody EditIncidentRequest incident){
        return ResponseEntity.ok(IncidentResponse.from(service.editIncident(id,incident)));
    }

}