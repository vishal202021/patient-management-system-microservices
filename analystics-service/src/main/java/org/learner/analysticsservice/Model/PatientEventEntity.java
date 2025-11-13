package org.learner.analysticsservice.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
public class PatientEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    private String patientId;
    private String patientName;
    private String patientEmail;
    private String eventType;
    private LocalDateTime timeStamp=LocalDateTime.now();
}
