package com.incident.management.model;

import com.incident.management.entity.Incident;
import com.incident.management.enums.Priority;
import com.incident.management.enums.Status;

import java.time.Instant;
import java.util.UUID;

public record IncidentSummary(UUID id, String title, Status status, Priority priority, String createdBy, String assignee, Instant updatedAt) {
}
