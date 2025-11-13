package org.learner.doctorservice.dto;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class DoctorRequestDto {

    @NotBlank(message = "Name is required")
    @Size(max = 100,message = "Name cannot exceed 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Size(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Specialization is required")
    @Size(max = 100,message = "Specialization cannot exceed 100 characters" )
    private String specialization;

    @NotBlank(message = "Phone is required")
    @Size(min = 10, max = 10, message = "Phone must be exactly 10 digits")
    private String phone;

    @NotBlank(message = "Availability is required")
    private String availability;

    private boolean active;




}
