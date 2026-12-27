package com.incident.management.model;

import com.incident.management.enums.Status;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull Status status) {
}
