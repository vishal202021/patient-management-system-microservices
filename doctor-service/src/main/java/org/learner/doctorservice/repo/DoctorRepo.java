package org.learner.doctorservice.repo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.learner.doctorservice.dto.DoctorResponseDTO;
import org.learner.doctorservice.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DoctorRepo extends JpaRepository<Doctor, UUID> {
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot( String email, UUID id);

    List<Doctor> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrSpecializationContainingIgnoreCase(String name, String email, String specialization);
}
