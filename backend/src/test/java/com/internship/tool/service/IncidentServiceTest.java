package com.internship.tool.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import com.internship.tool.dto.IncidentRequest;
import com.internship.tool.entity.AuditLog;
import com.internship.tool.entity.Incident;
import com.internship.tool.repository.AuditLogRepository;
import com.internship.tool.repository.IncidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private IncidentNotificationService notificationService;

    @InjectMocks
    private IncidentService incidentService;

    @Test
    void createShouldPersistIncidentAndWriteAuditLog() {
        IncidentRequest request = new IncidentRequest(
            "Broken seal",
            "Seal compromised during transit",
            "Open",
            "High",
            "Supply Chain",
            "Photo",
            "Dock 4",
            "A. Kumar",
            "J. Smith",
            LocalDate.now()
        );

        when(incidentRepository.countByDeletedFalse()).thenReturn(0L);
        when(incidentRepository.existsByIncidentNumber(any())).thenReturn(false);
        when(incidentRepository.save(any(Incident.class))).thenAnswer(invocation -> {
            Incident incident = invocation.getArgument(0);
            incident.setId(1L);
            return incident;
        });

        var response = incidentService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Broken seal");
        verify(auditLogRepository).save(any(AuditLog.class));
        verify(notificationService).sendCreated(any(Incident.class));
    }

    @Test
    void getShouldReturnNotFoundWhenMissing() {
        when(incidentRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        Exception ex = assertThrows(Exception.class, () -> incidentService.get(99L));
        assertThat(ex).hasMessageContaining("Incident not found");
    }

    @Test
    void listShouldMapRepositoryPageToResponses() {
        Incident incident = new Incident();
        incident.setId(1L);
        incident.setIncidentNumber("INC-2026-0001");
        incident.setTitle("Demo");
        incident.setDescription("Demo description");
        incident.setStatus("Open");
        incident.setPriority("High");
        incident.setIncidentDate(LocalDate.now());

        Page<Incident> page = new PageImpl<>(java.util.List.of(incident));
        when(incidentRepository.search(any(), any(), any())).thenReturn(page);

        var result = incidentService.list("demo", null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).incidentNumber()).isEqualTo("INC-2026-0001");
        verify(notificationService, never()).sendCreated(any());
    }
}
