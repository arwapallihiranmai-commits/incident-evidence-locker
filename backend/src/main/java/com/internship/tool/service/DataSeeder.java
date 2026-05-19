package com.internship.tool.service;

import java.time.LocalDate;
import java.util.List;

import com.internship.tool.entity.Incident;
import com.internship.tool.repository.IncidentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final IncidentRepository incidentRepository;

    public DataSeeder(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (incidentRepository.countByDeletedFalse() > 0) {
            return;
        }

        incidentRepository.saveAll(List.of(
            seed("Broken seal on shipment", "Warehouse seal was compromised during transit.", "Open", "High", "Supply Chain", "Photo", "Dock 4", "A. Kumar", "J. Smith", LocalDate.now().minusDays(2)),
            seed("Camera footage request", "Security team requested footage for a compliance review.", "In Review", "Medium", "Security", "Video", "Lobby", "R. Singh", "P. Chen", LocalDate.now().minusDays(1)),
            seed("Package misroute", "Parcel delivered to the wrong site and needs re-routing.", "Resolved", "Low", "Logistics", "Document", "Gate 2", "M. Ali", "S. Patel", LocalDate.now().minusDays(5)),
            seed("Visitor badge discrepancy", "Badge records do not match visitor log for the afternoon shift.", "Open", "Medium", "Facilities", "Image", "Reception", "N. Shah", "T. Brown", LocalDate.now()),
            seed("Missing evidence envelope", "Envelope not found in evidence locker after shift handover.", "Archived", "High", "Evidence", "Document", "Locker Room", "L. Gomez", "C. Davis", LocalDate.now().minusDays(8))
        ));
    }

    private Incident seed(String title, String description, String status, String priority, String category, String evidenceType, String location, String reporter, String assignedTo, LocalDate date) {
        Incident incident = new Incident();
        incident.setIncidentNumber("SEED-" + Math.abs(title.hashCode()));
        incident.setTitle(title);
        incident.setDescription(description);
        incident.setStatus(status);
        incident.setPriority(priority);
        incident.setCategory(category);
        incident.setEvidenceType(evidenceType);
        incident.setLocation(location);
        incident.setReporterName(reporter);
        incident.setAssignedTo(assignedTo);
        incident.setIncidentDate(date);
        return incident;
    }
}
