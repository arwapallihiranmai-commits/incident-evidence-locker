package com.internship.tool.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.internship.tool.dto.DashboardStatsResponse;
import com.internship.tool.dto.IncidentRequest;
import com.internship.tool.dto.IncidentResponse;
import com.internship.tool.dto.StatusCount;
import com.internship.tool.dto.UploadResponse;
import com.internship.tool.service.IncidentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class IncidentControllerTest {

    @Mock
    private IncidentService incidentService;

    @InjectMocks
    private IncidentController incidentController;

    @Test
    void listShouldDelegateToService() {
        IncidentResponse response = new IncidentResponse(1L, "INC-2026-0001", "Title", "Description", "Open", "High", "Cat", "Photo", "Dock", "Reporter", "Assignee", LocalDate.now(), LocalDateTime.now(), LocalDateTime.now(), false);
        Page<IncidentResponse> page = new PageImpl<>(List.of(response));
        when(incidentService.list(eq("seal"), eq("Open"), any(Pageable.class))).thenReturn(page);

        Page<IncidentResponse> result = incidentController.list("seal", "Open", 0, 10);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).incidentNumber()).isEqualTo("INC-2026-0001");
        verify(incidentService).list(eq("seal"), eq("Open"), any(Pageable.class));
    }

    @Test
    void searchShouldDelegateToService() {
        Page<IncidentResponse> page = new PageImpl<>(List.of());
        when(incidentService.list(eq("camera"), eq("Resolved"), any(Pageable.class))).thenReturn(page);

        Page<IncidentResponse> result = incidentController.search("camera", "Resolved", 1, 5);

        assertThat(result).isEqualTo(page);
        verify(incidentService).list(eq("camera"), eq("Resolved"), any(Pageable.class));
    }

    @Test
    void getShouldDelegateToService() {
        IncidentResponse response = new IncidentResponse(1L, "INC-2026-0001", "Title", "Description", "Open", "High", null, null, null, null, null, LocalDate.now(), LocalDateTime.now(), LocalDateTime.now(), false);
        when(incidentService.get(7L)).thenReturn(response);

        IncidentResponse result = incidentController.get(7L);

        assertThat(result.incidentNumber()).isEqualTo("INC-2026-0001");
        verify(incidentService).get(7L);
    }

    @Test
    void createShouldDelegateToService() {
        IncidentRequest request = new IncidentRequest("Title", "Description", "Open", "High", null, null, null, null, null, LocalDate.now());
        IncidentResponse response = new IncidentResponse(1L, "INC-2026-0001", "Title", "Description", "Open", "High", null, null, null, null, null, LocalDate.now(), LocalDateTime.now(), LocalDateTime.now(), false);
        when(incidentService.create(request)).thenReturn(response);

        IncidentResponse result = incidentController.create(request);

        assertThat(result.id()).isEqualTo(1L);
        verify(incidentService).create(request);
    }

    @Test
    void updateShouldDelegateToService() {
        IncidentRequest request = new IncidentRequest("Title", "Description", "Open", "High", null, null, null, null, null, LocalDate.now());
        IncidentResponse response = new IncidentResponse(2L, "INC-2026-0002", "Title", "Description", "Open", "High", null, null, null, null, null, LocalDate.now(), LocalDateTime.now(), LocalDateTime.now(), false);
        when(incidentService.update(2L, request)).thenReturn(response);

        IncidentResponse result = incidentController.update(2L, request);

        assertThat(result.incidentNumber()).isEqualTo("INC-2026-0002");
        verify(incidentService).update(2L, request);
    }

    @Test
    void deleteShouldReturnNoContent() {
        ResponseEntity<Void> result = incidentController.delete(9L);

        assertThat(result.getStatusCode().value()).isEqualTo(204);
        verify(incidentService).delete(9L);
    }

    @Test
    void statsShouldDelegateToService() {
        DashboardStatsResponse response = new DashboardStatsResponse(5, 2, 1, 1, 1, List.of(new StatusCount("Open", 2)), List.of());
        when(incidentService.stats()).thenReturn(response);

        DashboardStatsResponse result = incidentController.stats();

        assertThat(result.total()).isEqualTo(5);
        verify(incidentService).stats();
    }

    @Test
    void recentShouldDelegateToService() {
        when(incidentService.recent()).thenReturn(List.of());

        List<IncidentResponse> result = incidentController.recent();

        assertThat(result).isEmpty();
        verify(incidentService).recent();
    }

    @Test
    void exportCsvShouldSetAttachmentHeader() {
        when(incidentService.exportCsv()).thenReturn("header\nvalue\n");

        ResponseEntity<String> result = incidentController.exportCsv();

        assertThat(result.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION)).contains("incidents.csv");
        assertThat(result.getBody()).contains("header");
        verify(incidentService).exportCsv();
    }

    @Test
    void uploadShouldDelegateToService() {
        MockMultipartFile file = new MockMultipartFile("file", "evidence.png", "image/png", new byte[] {1, 2, 3});
        UploadResponse response = new UploadResponse(true, "File validated successfully", "evidence.png", 3L);
        when(incidentService.validateUpload(file)).thenReturn(response);

        UploadResponse result = incidentController.upload(file);

        assertThat(result.success()).isTrue();
        verify(incidentService).validateUpload(file);
    }
}
