package com.incident.management.service;

import com.incident.management.entity.Incident;
import com.incident.management.enums.Status;
import com.incident.management.exception.IncidentNotFoundException;
import com.incident.management.model.IncidentRequest;
import com.incident.management.repository.IncidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class IncidentService {

    private final IncidentRepository repository;

    public IncidentService(IncidentRepository repository){
        this.repository = repository;
    }


    public Incident create(IncidentRequest incidentRequest){
        Incident incident = new Incident();
        incident.setTitle(incidentRequest.getTitle());
        incident.setDescription(incidentRequest.getDescription());
        incident.setPriority(incidentRequest.getPriority());
        incident.setAssignee(incidentRequest.getAssignee());
        incident.setStatus(Status.OPEN);
        incident.setCreatedBy("system");
        Instant t = Instant.now();
        incident.setCreatedAt(t);
        incident.setUpdatedAt(t);
        return repository.save(incident);
    }

    public Incident get(UUID Id) {
        return repository.findById(Id).orElseThrow(()->new IncidentNotFoundException(Id));
    }
}
