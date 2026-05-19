package com.internship.tool.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record IncidentRequest(
    @NotBlank(message = "Title is required") String title,
    @NotBlank(message = "Description is required") String description,
    @NotBlank(message = "Status is required") String status,
    @NotBlank(message = "Priority is required") String priority,
    String category,
    String evidenceType,
    String location,
    String reporterName,
    String assignedTo,
    @NotNull(message = "Incident date is required") LocalDate incidentDate
) {}
