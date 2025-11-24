package org.learner.patientservice.service;
import org.learner.patientservice.dto.PatientRequestDTO;
import org.learner.patientservice.dto.PatientResponseDTO;
import org.learner.patientservice.exception.EmailAlreadyExistsException;
import org.learner.patientservice.exception.PatientNotFoundException;
import org.learner.patientservice.exception.ResourceNotFoundException;
import org.learner.patientservice.grpc.BillingServiceGrpcClient;
import org.learner.patientservice.kafka.KafkaProducer;
import org.learner.patientservice.mapper.PatientMapper;
import org.learner.patientservice.model.Patient;
import org.learner.patientservice.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient  billingServiceGrpcClient;
     private  final KafkaProducer kafkaProducer;

    @Autowired
    public PatientService(PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }

    public List<PatientResponseDTO> getPatients() {
        List<Patient> patients = patientRepository.findAll();
        return patients.stream()
                .map(patient -> PatientMapper.toDTO(patient)).toList();
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO) {
        if (patientRepository.existsByEmail(patientRequestDTO.getEmail())) {
            throw new EmailAlreadyExistsException("A patient with this email already exists " + patientRequestDTO.getEmail());

        }
        Patient newPatient = patientRepository.save(
                PatientMapper.toModel(patientRequestDTO));

        billingServiceGrpcClient.createBillingAccount(newPatient.getId().toString(),newPatient.getName(),newPatient.getEmail());

        kafkaProducer.sendEvent(newPatient);

        return PatientMapper.toDTO(newPatient);
    }

    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO patientRequestDTO) {
        Patient patient = patientRepository.findById(id).orElseThrow(() -> new
                PatientNotFoundException("Patient not found with id: "+ id));
        if(patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(),id)) {
            throw new EmailAlreadyExistsException("A patient with this email already exists " + patientRequestDTO.getEmail());
        }
        patient.setName(patientRequestDTO.getName());
        patient.setAddress(patientRequestDTO.getAddress());
        patient.setEmail(patientRequestDTO.getEmail());
        patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
        Patient updatedPatient= patientRepository.save(patient);
        return PatientMapper.toDTO(updatedPatient);

    }
    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }

    public PatientResponseDTO getPatientByEmail(String email) {
        Patient patient=patientRepository.getPatientByEmail(email);
         if(patient==null){
             throw new ResourceNotFoundException("Patient not found with email: "+ email);
         }
        return PatientMapper.toDTO(patient);
    }

    public Long getTodayCount() {

        return patientRepository.countByRegisteredDate(LocalDate.now());
    }

    public Long getMonthlyPatientCount() {
            LocalDate start = LocalDate.now().withDayOfMonth(1);
            LocalDate end = start.plusMonths(1);

            return patientRepository.countPatientsThisMonth(start, end);
        }


}
