package com.internship.tool.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record IncidentResponse(
    Long id,
    String incidentNumber,
    String title,
    String description,
    String status,
    String priority,
    String category,
    String evidenceType,
    String location,
    String reporterName,
    String assignedTo,
    LocalDate incidentDate,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    boolean deleted
) {}
