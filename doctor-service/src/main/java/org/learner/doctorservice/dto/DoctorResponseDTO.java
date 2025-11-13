package org.learner.doctorservice.dto;

import lombok.Data;

@Data
public class DoctorResponseDTO {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String specialization;
    private String availability;
    private boolean active;
}
