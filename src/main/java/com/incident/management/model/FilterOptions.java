package com.incident.management.model;

import com.incident.management.enums.Priority;
import com.incident.management.enums.Status;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record FilterOptions(@Min(0) Integer pageNumber, @Min(1) @Max(50) Integer pageSize, Status status, Priority priority, String assignee, String createdBy, String title) {
    public FilterOptions {
        if (pageNumber == null) pageNumber = 0;
        if (pageSize == null)   pageSize = 20;
        if (title != null)      title = title.trim();
    }
}
