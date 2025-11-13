package org.learner.appointmentservice.kafka;
import appointment.events.AppointmentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducer.class);
    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private static final String TOPIC = "Appointment";
    public KafkaProducer(KafkaTemplate<String, byte[]> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendAppointmentEvent(AppointmentEvent event) {
        try{
            byte[] data=event.toByteArray();
            kafkaTemplate.send(TOPIC,data);
            logger.info("send appointment event {}",event);
        }catch(Exception e){
            logger.error("send appointment event error",e);
        }

    }

}
