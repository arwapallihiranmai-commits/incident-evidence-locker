package com.internship.tool.service;

import com.internship.tool.entity.Incident;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class IncidentNotificationService {

    private static final Logger log = LoggerFactory.getLogger(IncidentNotificationService.class);

    private final JavaMailSender mailSender;
    private final String mailTo;
    private final String mailFrom;

    public IncidentNotificationService(
        JavaMailSender mailSender,
        @Value("${MAIL_TO:}") String mailTo,
        @Value("${MAIL_USERNAME:}") String mailFrom
    ) {
        this.mailSender = mailSender;
        this.mailTo = mailTo;
        this.mailFrom = mailFrom;
    }

    public void sendCreated(Incident incident) {
        send("Incident created: " + incident.getIncidentNumber(), buildBody("created", incident));
    }

    public void sendUpdated(Incident incident) {
        send("Incident updated: " + incident.getIncidentNumber(), buildBody("updated", incident));
    }

    public void sendDeleted(Incident incident) {
        send("Incident deleted: " + incident.getIncidentNumber(), buildBody("deleted", incident));
    }

    private void send(String subject, String body) {
        if (mailTo == null || mailTo.isBlank() || mailFrom == null || mailFrom.isBlank()) {
            log.debug("Mail skipped because MAIL_TO or MAIL_USERNAME is blank");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(mailTo);
            helper.setSubject(subject);
            helper.setText(body, false);
            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("Unable to send incident notification email: {}", ex.getMessage());
        }
    }

    private String buildBody(String action, Incident incident) {
        return String.join(System.lineSeparator(),
            "Incident was " + action + ".",
            "Number: " + incident.getIncidentNumber(),
            "Title: " + incident.getTitle(),
            "Status: " + incident.getStatus(),
            "Priority: " + incident.getPriority(),
            "Location: " + nullSafe(incident.getLocation()),
            "Description: " + nullSafe(incident.getDescription())
        );
    }

    private String nullSafe(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }
}
