package com.internship.tool.service;

import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.Set;

import com.internship.tool.dto.DashboardStatsResponse;
import com.internship.tool.dto.IncidentRequest;
import com.internship.tool.dto.IncidentResponse;
import com.internship.tool.dto.StatusCount;
import com.internship.tool.dto.UploadResponse;
import com.internship.tool.entity.AuditLog;
import com.internship.tool.entity.Incident;
import com.internship.tool.exception.BadRequestException;
import com.internship.tool.exception.ResourceNotFoundException;
import com.internship.tool.repository.AuditLogRepository;
import com.internship.tool.repository.IncidentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class IncidentService {

    private static final Set<String> ALLOWED_UPLOAD_EXTENSIONS = Set.of("csv", "pdf", "png", "jpg", "jpeg");
    private static final Set<String> ALLOWED_UPLOAD_TYPES = Set.of(
        "text/csv",
        "application/pdf",
        "image/png",
        "image/jpeg"
    );
    private static final long MAX_UPLOAD_SIZE = 10L * 1024 * 1024;

    private final IncidentRepository incidentRepository;
    private final AuditLogRepository auditLogRepository;
    private final IncidentNotificationService notificationService;

    public IncidentService(
        IncidentRepository incidentRepository,
        AuditLogRepository auditLogRepository,
        IncidentNotificationService notificationService
    ) {
        this.incidentRepository = incidentRepository;
        this.auditLogRepository = auditLogRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<IncidentResponse> list(String q, String status, Pageable pageable) {
        return incidentRepository.search(normalize(q), normalize(status), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public IncidentResponse get(Long id) {
        return toResponse(findIncident(id));
    }

    @Transactional
    public IncidentResponse create(IncidentRequest request) {
        Incident incident = new Incident();
        populate(incident, request);
        incident.setIncidentNumber(generateIncidentNumber());
        Incident saved = incidentRepository.save(incident);
        logAction("CREATE", saved, "Created incident " + saved.getIncidentNumber());
        notificationService.sendCreated(saved);
        return toResponse(saved);
    }

    @Transactional
    public IncidentResponse update(Long id, IncidentRequest request) {
        Incident incident = findIncident(id);
        populate(incident, request);
        Incident saved = incidentRepository.save(incident);
        logAction("UPDATE", saved, "Updated incident " + saved.getIncidentNumber());
        notificationService.sendUpdated(saved);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Incident incident = findIncident(id);
        incident.setDeleted(true);
        incidentRepository.save(incident);
        logAction("DELETE", incident, "Soft deleted incident " + incident.getIncidentNumber());
        notificationService.sendDeleted(incident);
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse stats() {
        long total = incidentRepository.countByDeletedFalse();
        long open = incidentRepository.countByDeletedFalseAndStatusIgnoreCase("Open");
        long inReview = incidentRepository.countByDeletedFalseAndStatusIgnoreCase("In Review");
        long resolved = incidentRepository.countByDeletedFalseAndStatusIgnoreCase("Resolved");
        long archived = incidentRepository.countByDeletedFalseAndStatusIgnoreCase("Archived");

        var statusCounts = java.util.List.of(
            new StatusCount("Open", open),
            new StatusCount("In Review", inReview),
            new StatusCount("Resolved", resolved),
            new StatusCount("Archived", archived)
        );

        var recentIncidents = incidentRepository.findTop5ByDeletedFalseOrderByCreatedAtDesc()
            .stream()
            .map(this::toResponse)
            .toList();

        return new DashboardStatsResponse(total, open, inReview, resolved, archived, statusCounts, recentIncidents);
    }

    @Transactional(readOnly = true)
    public java.util.List<IncidentResponse> recent() {
        return incidentRepository.findTop5ByDeletedFalseOrderByCreatedAtDesc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public String exportCsv() {
        var incidents = incidentRepository.findAllByDeletedFalseOrderByCreatedAtDesc();
        StringBuilder csv = new StringBuilder();
        csv.append("incidentNumber,title,description,status,priority,category,evidenceType,location,reporterName,assignedTo,incidentDate,createdAt,updatedAt\n");
        for (Incident incident : incidents) {
            csv.append(csvCell(incident.getIncidentNumber())).append(',')
               .append(csvCell(incident.getTitle())).append(',')
               .append(csvCell(incident.getDescription())).append(',')
               .append(csvCell(incident.getStatus())).append(',')
               .append(csvCell(incident.getPriority())).append(',')
               .append(csvCell(incident.getCategory())).append(',')
               .append(csvCell(incident.getEvidenceType())).append(',')
               .append(csvCell(incident.getLocation())).append(',')
               .append(csvCell(incident.getReporterName())).append(',')
               .append(csvCell(incident.getAssignedTo())).append(',')
               .append(csvCell(incident.getIncidentDate() == null ? null : incident.getIncidentDate().format(DateTimeFormatter.ISO_DATE))).append(',')
               .append(csvCell(incident.getCreatedAt() == null ? null : incident.getCreatedAt().toString())).append(',')
               .append(csvCell(incident.getUpdatedAt() == null ? null : incident.getUpdatedAt().toString()))
               .append('\n');
        }
        return csv.toString();
    }

    @Transactional
    public UploadResponse validateUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Upload file is required");
        }
        if (file.getSize() > MAX_UPLOAD_SIZE) {
            throw new BadRequestException("File must be 10 MB or smaller");
        }

        String fileName = file.getOriginalFilename() == null ? "uploaded-file" : file.getOriginalFilename();
        String extension = extensionOf(fileName).toLowerCase();
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();

        if (!ALLOWED_UPLOAD_EXTENSIONS.contains(extension) && !ALLOWED_UPLOAD_TYPES.contains(contentType)) {
            throw new BadRequestException("Only CSV, PDF, PNG, JPG, and JPEG files are allowed");
        }

        return new UploadResponse(true, "File validated successfully", fileName, file.getSize());
    }

    private Incident findIncident(Long id) {
        return incidentRepository.findByIdAndDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Incident not found with id " + id));
    }

    private void populate(Incident incident, IncidentRequest request) {
        incident.setTitle(request.title());
        incident.setDescription(request.description());
        incident.setStatus(request.status());
        incident.setPriority(request.priority());
        incident.setCategory(request.category());
        incident.setEvidenceType(request.evidenceType());
        incident.setLocation(request.location());
        incident.setReporterName(request.reporterName());
        incident.setAssignedTo(request.assignedTo());
        incident.setIncidentDate(request.incidentDate());
    }

    private void logAction(String action, Incident incident, String message) {
        AuditLog auditLog = new AuditLog();
        auditLog.setActionType(action);
        auditLog.setEntityName("Incident");
        auditLog.setEntityId(incident.getId());
        auditLog.setMessage(message);
        auditLog.setDetails(incident.getIncidentNumber() + " | " + incident.getTitle());
        auditLogRepository.save(auditLog);
    }

    private IncidentResponse toResponse(Incident incident) {
        return new IncidentResponse(
            incident.getId(),
            incident.getIncidentNumber(),
            incident.getTitle(),
            incident.getDescription(),
            incident.getStatus(),
            incident.getPriority(),
            incident.getCategory(),
            incident.getEvidenceType(),
            incident.getLocation(),
            incident.getReporterName(),
            incident.getAssignedTo(),
            incident.getIncidentDate(),
            incident.getCreatedAt(),
            incident.getUpdatedAt(),
            incident.isDeleted()
        );
    }

    private String generateIncidentNumber() {
        String prefix = "INC-" + Year.now().getValue() + "-";
        long counter = incidentRepository.countByDeletedFalse() + 1;
        String candidate = prefix + String.format("%04d", counter);
        while (incidentRepository.existsByIncidentNumber(candidate)) {
            counter++;
            candidate = prefix + String.format("%04d", counter);
        }
        return candidate;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String csvCell(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot == -1 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1);
    }
}
