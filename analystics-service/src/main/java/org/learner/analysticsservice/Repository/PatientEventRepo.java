package org.learner.analysticsservice.Repository;

import org.learner.analysticsservice.Model.PatientEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;


@Repository
public interface PatientEventRepo extends JpaRepository<PatientEventEntity, UUID> {
    long countByEventType(String patientCreated);

    @Query(value = """
    SELECT 
        DATE(time_stamp) as date,
        COUNT(*) AS total 
         FROM patient_event_entity
         GROUP BY DATE(time_stamp)
        ORDER BY DATE(time_stamp)
        """,nativeQuery = true)
    List<Map<String, Object>> findDailyCreatedCount();
}
