package com.incident.management.model;

import com.incident.management.enums.Priority;
import com.incident.management.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class IncidentRequest {
    @NotBlank(message = "Title is required to create the incident")
    @Size(min = 2, max = 256, message = "Title should be of minimum 2 chars and max 256")
    private String title;

    @NotBlank(message = "Description is required to create the incident")
    @Size(min = 5, max = 1024, message = "Description should be of minimum 5 chars and max 1024")
    private String description;

    @NotNull(message = "Priority is required to be assigned to incident")
    private Priority priority;

    @Size(max = 64, message = "Assignee should be of maximum 64")
    private String assignee;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public String getAssignee() {
        return assignee;
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }
}
