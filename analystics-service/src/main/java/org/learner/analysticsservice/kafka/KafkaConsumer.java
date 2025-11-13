package org.learner.analysticsservice.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import org.learner.analysticsservice.Model.PatientEventEntity;
import org.learner.analysticsservice.Repository.PatientEventRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);
    private final PatientEventRepo patientEventRepo;

    public KafkaConsumer(PatientEventRepo patientEventRepo) {
        this.patientEventRepo = patientEventRepo;
    }

    @KafkaListener(topics = "patient",groupId = "analystics-service")
    public void consumeEvent(byte[] event){
        try {
            PatientEvent patientEvent= PatientEvent.parseFrom(event);
            PatientEventEntity patientEventEntity = new PatientEventEntity();
            patientEventEntity.setPatientId(patientEvent.getPatientId());
            patientEventEntity.setPatientName(patientEvent.getName());
            patientEventEntity.setPatientEmail(patientEvent.getEmail());
            patientEventEntity.setEventType(patientEvent.getEventType());
            patientEventRepo.save(patientEventEntity);

            log.info("Received Patient Event from Kafka Consumer: [PatientId={},PatientName={},PatientEmail={},PatientEvent={}]"
                    ,patientEvent.getPatientId(),patientEvent.getName(),patientEvent.getEmail(),patientEvent.getEventType());

        } catch (InvalidProtocolBufferException e) {
            log.error("Error deserializing event {}",e.getMessage());
        }
    }
}
