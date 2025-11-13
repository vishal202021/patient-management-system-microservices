package org.learner.patientservice.repository;

import org.learner.patientservice.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

 boolean existsByEmail(String email);
 boolean existsByEmailAndIdNot(String email, UUID id);

    Patient getPatientByEmail(String email);
}
