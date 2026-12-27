package com.incident.management.service;

import com.incident.management.entity.Incident;
import com.incident.management.enums.Status;
import com.incident.management.exception.IncidentNotFoundException;
import com.incident.management.exception.InvalidStatusTransitionException;
import com.incident.management.model.*;
import com.incident.management.repository.IncidentRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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

    private Specification<Incident> buildSpecs(FilterOptions filters){
        return (root, query, cb) ->{
            List<Predicate> p = new ArrayList<>();
            if(filters.createdBy()!=null && !filters.createdBy().trim().isEmpty()) p.add(cb.equal(root.get("createdBy"), filters.createdBy()));
            if(filters.assignee()!=null && !filters.assignee().trim().isEmpty()) p.add(cb.equal(root.get("assignee"), filters.assignee()));
            if(filters.status()!=null) p.add(cb.equal(root.get("status"), filters.status()));
            if(filters.priority()!=null) p.add(cb.equal(root.get("priority"), filters.priority()));
            if(filters.title()!=null) p.add(cb.like(cb.lower(root.get("title")), '%'+filters.title().toLowerCase()+'%'));
            return cb.and(p.toArray(new Predicate[0]));
        };
    }

    public PageResponse<IncidentSummary> getFilteredIncidents(FilterOptions filters){
        Specification<Incident> spec = buildSpecs(filters);
        Pageable pageable = PageRequest.of(
                filters.pageNumber(),
                filters.pageSize(),
                Sort.by(Sort.Direction.DESC,"updatedAt")
                        .and(Sort.by(Sort.Direction.ASC, "id"))
        );
        Page<Incident> incidents = repository.findAll(spec, pageable);
        List<IncidentSummary> incidentSummaries = incidents.getContent()
                .stream()
                .map(d -> new IncidentSummary(d.getId(), d.getTitle(), d.getStatus(), d.getPriority(), d.getCreatedBy(), d.getAssignee(), d.getUpdatedAt()))
                .toList();
        return new PageResponse<>(incidentSummaries, incidents);
    }
    @Transactional
    public Incident updateStatus(UUID id, UpdateStatusRequest newStatus){
        Incident incident = get(id);
        if(!incident.getStatus().canMoveTo(newStatus.status())){
            throw new InvalidStatusTransitionException(incident.getStatus(), newStatus.status());
        }else{
            incident.setStatus(newStatus.status());
            incident.setUpdatedAt(Instant.now());
            return repository.save(incident);
        }
    }
    @Transactional
    public Incident editIncident(UUID id, EditIncidentRequest incident){
        Incident incident1 = get(id);
        if(!incident1.getVersion().equals(incident.getVersion())){
            throw new ObjectOptimisticLockingFailureException("version miss match, refresh to continue",null);
        }
        if(incident.getTitle()!=null){
            incident1.setTitle(incident.getTitle());
        }
        if(incident.getAssignee()!=null){
            if(incident.getAssignee().trim().isEmpty()){
                incident1.setAssignee(null);
            }else{
                incident1.setAssignee(incident.getAssignee().trim());
            }
        }
        if(incident.getDescription()!=null){
            incident1.setDescription(incident.getDescription());
        }
        if(incident.getPriority()!=null){
            incident1.setPriority(incident.getPriority());
        }
        incident1.setUpdatedAt(Instant.now());
        return repository.save(incident1);
    }
}
