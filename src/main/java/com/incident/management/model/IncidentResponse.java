package com.incident.management.model;

import com.incident.management.entity.Incident;
import com.incident.management.enums.Priority;
import com.incident.management.enums.Status;

import java.time.Instant;
import java.util.UUID;

public record IncidentResponse(UUID id,String title, String description, Priority priority, Status status, Instant createdAt, Instant updatedAt, String createdBy, String assignee, Long version) {
    public static IncidentResponse from(Incident incident){
        return new IncidentResponse(
        incident.getId(),
        incident.getTitle(),
        incident.getDescription(),
        incident.getPriority(),
        incident.getStatus(),
        incident.getCreatedAt(),
        incident.getUpdatedAt(),
        incident.getCreatedBy(),
        incident.getAssignee(),
        incident.getVersion());
    }
}
