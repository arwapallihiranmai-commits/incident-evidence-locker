package com.internship.tool.service;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Properties;

import com.internship.tool.entity.Incident;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mail.javamail.JavaMailSender;

class IncidentNotificationServiceTest {

    @Test
    void sendCreatedShouldSendMailWhenRecipientsConfigured() {
        JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        IncidentNotificationService service = new IncidentNotificationService(mailSender, "to@example.com", "from@example.com");
        Incident incident = sampleIncident();

        service.sendCreated(incident);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void sendCreatedShouldSkipWhenMailNotConfigured() {
        JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
        IncidentNotificationService service = new IncidentNotificationService(mailSender, "", "");

        service.sendCreated(sampleIncident());

        verify(mailSender, never()).send(Mockito.any(MimeMessage.class));
    }

    private Incident sampleIncident() {
        Incident incident = new Incident();
        incident.setIncidentNumber("INC-2026-0001");
        incident.setTitle("Broken seal");
        incident.setDescription("Seal compromised during transit");
        incident.setStatus("Open");
        incident.setPriority("High");
        incident.setLocation("Dock 4");
        return incident;
    }
}
