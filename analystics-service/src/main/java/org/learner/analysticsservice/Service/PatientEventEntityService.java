package org.learner.analysticsservice.Service;

import org.learner.analysticsservice.Model.PatientEventEntity;
import org.learner.analysticsservice.Repository.PatientEventRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PatientEventEntityService {

    private final PatientEventRepo patientEventRepo;

    @Autowired
    public PatientEventEntityService(PatientEventRepo patientEventRepo) {
        this.patientEventRepo = patientEventRepo;
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> response = new HashMap<>();
        long createdCount=patientEventRepo.countByEventType("PATIENT_CREATED");
        response.put("totalCreated", createdCount);
        response.put("totalEvents", patientEventRepo.count());
        return response;
    }

    public List<Map<String, Object>> getDaily() {
        return patientEventRepo.findDailyCreatedCount();
    }

    public List<PatientEventEntity> getEvents() {
        return patientEventRepo.findAll();
    }
}
