package org.learner.patientservice.repository;

import org.learner.patientservice.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

 boolean existsByEmail(String email);
 boolean existsByEmailAndIdNot(String email, UUID id);

    Patient getPatientByEmail(String email);

    Long countByRegisteredDate(LocalDate date);

    @Query("""
       SELECT COUNT(p)
       FROM Patient p
       WHERE p.registeredDate >= :start
         AND p.registeredDate < :end
       """)
    Long countPatientsThisMonth(@Param("start") LocalDate start,
                                @Param("end") LocalDate end);

}
