package org.learner.aiservices.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class AiModel {
    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    private UUID id;
    private String sessionId;
    private String role;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
