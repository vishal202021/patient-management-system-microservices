package org.learner.appointmentservice.repo;

import org.learner.appointmentservice.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentRepo extends JpaRepository<Appointment, UUID> {
    List<Appointment> findByPatientId(String patientId);

    List<Appointment> findByDoctorId(String doctorId);

    Long countByAppointmentTimeBetween(LocalDateTime start, LocalDateTime end);

    Long countByStatusIgnoreCase(String status);
}
