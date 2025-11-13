package org.learner.notificationservice.kafka;

import appointment.events.AppointmentEvent;
import com.google.protobuf.InvalidProtocolBufferException;
import org.learner.notificationservice.EmailService.EmailService;
import org.learner.notificationservice.Model.Notification;
import org.learner.notificationservice.repo.NotificationRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

import java.time.LocalDateTime;

@Service
public class KafkaConsumer {

    private final NotificationRepo notificationRepo;
    private final EmailService emailService;
    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumer.class);
    @Autowired
    public KafkaConsumer(NotificationRepo notificationRepo, EmailService emailService) {
        this.notificationRepo = notificationRepo;
        this.emailService = emailService;
    }

    @KafkaListener(topics = "patient",groupId = "notification-service")
    public void consumeEvent(byte[] event){
        try {
            PatientEvent patientEvent=PatientEvent.parseFrom(event);
            String msg=String.format("New patient registered: %s (%s)",patientEvent.getName(),patientEvent.getEmail());
            Notification notification=Notification.builder()
                    .userId(patientEvent.getPatientId())
                    .message(msg)
                    .type(patientEvent.getEventType())
                    .email(patientEvent.getEmail())
                    .createdAt(LocalDateTime.now())
                    .build();
            notificationRepo.save(notification);

            String subject = "🩺 New Patient Registered";
            String body = "Hello Admin,\n\nA new patient has been registered:\n\n" +
                    "Name: " + patientEvent.getName() + "\n" +
                    "Email: " + patientEvent.getEmail() + "\n" +
                    "Event Type: " + patientEvent.getEventType() + "\n\n" +
                    "Regards,\nPatient Management System";
            emailService.sendEmail("vishaljadhav55429@gmail.com",subject,body);
            System.out.println("✅ Notification created and email sent for " + patientEvent.getName());
        } catch (InvalidProtocolBufferException e) {
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics ="Appointment",groupId = "notification-service")
    public void consumeAppointmentEvents(byte[] event){
        try{
            AppointmentEvent appointmentEvent=AppointmentEvent.parseFrom(event);
            logger.info("New appointment event received: " + appointmentEvent);

            String msg=String.format(
                    "%s | Appointment ID: %s | Doctor ID: %s | Time: %s",
                    appointmentEvent.getMessage(),
                    appointmentEvent.getAppointmentId(),
                    appointmentEvent.getDoctorId(),
                    appointmentEvent.getAppointmentTime()
            );

          Notification notification=Notification.builder()
                  .userId(appointmentEvent.getPatientId())
                  .message(msg)
                  .type(appointmentEvent.getStatus())
                  .createdAt(LocalDateTime.now())
                  .build();
          notificationRepo.save(notification);

          String subject="Appointment "+appointmentEvent.getStatus();
          String body="Hello Admin,\n\n" +
                      "Appointment ID: "+ appointmentEvent.getAppointmentId()+"\n"+
                  "Patient ID: " + appointmentEvent.getPatientId() + "\n" +
                  "Doctor ID: " + appointmentEvent.getDoctorId() + "\n" +
                  "Status: " + appointmentEvent.getStatus() + "\n" +
                  "Time: " + appointmentEvent.getAppointmentTime() + "\n\n" +
                  "Message: " + appointmentEvent.getMessage() + "\n\n" +
                  "Regards,\nSmart Hospital System";
          emailService.sendEmail("vishaljadhav55429@gmail.com",subject,body);

        } catch (InvalidProtocolBufferException e) {
            logger.error("Failed to parse AppointmentEvent from protobuf", e);
        }
        catch (Exception e){
            logger.error("Error while processing AppointmentEvent", e);
        }
    }
}
