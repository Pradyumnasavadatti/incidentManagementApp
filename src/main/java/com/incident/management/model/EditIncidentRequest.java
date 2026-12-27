package com.incident.management.model;

import com.incident.management.enums.Priority;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class EditIncidentRequest {
    @Size(min = 2, max = 256, message = "Title should be of minimum 2 chars and max 256")
    @Pattern(regexp = "\\S.*", message = "title must not be blank")
    private String title;

    @Size(min = 5, max = 1024, message = "Description should be of minimum 5 chars and max 1024")
    @Pattern(regexp = "(?s).*\\\\S.*", message = "description must not be blank")
    private String description;

    private Priority priority;

    @Size(max = 64, message = "Assignee should be of maximum 64")
    private String assignee;

    @NotNull(message = "version is required")
    Long version;

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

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
