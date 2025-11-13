package org.learner.patientservice.kafka;
import org.learner.patientservice.model.Patient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducer.class);
    private final KafkaTemplate<String,byte[]>  kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String,byte[]> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEvent(Patient patient) {
        PatientEvent event=PatientEvent.newBuilder()
                .setPatientId(patient.getId().toString())
                .setName(patient.getName())
                .setEmail(patient.getEmail())
                .setEventType("PATIENT_CREATED")
                .build();

           try {
               kafkaTemplate.send("patient",event.toByteArray())
                       .whenComplete((result,error)->{
                           if(error==null){
                               log.info("Event sent successfully: {}",patient.getName());
                           }else{
                               log.error("Failed to send event for patient {}: {}",patient.getName(), error.getMessage());
                           }
                       });
           }catch (Exception e){
               log.error("Error sending event: {}",e.getMessage());
           }
    }
}
