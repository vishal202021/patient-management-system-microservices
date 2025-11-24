package org.learner.appointmentservice.service;
import appointment.events.AppointmentEvent;
import org.learner.appointmentservice.kafka.KafkaProducer;
import org.learner.appointmentservice.model.Appointment;
import org.learner.appointmentservice.repo.AppointmentRepo;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentRepo appointmentRepo;
    private final KafkaProducer kafkaProducer;
    public AppointmentService( AppointmentRepo appointmentRepo, KafkaProducer kafkaProducer) {
        this.appointmentRepo = appointmentRepo;
        this.kafkaProducer = kafkaProducer;
    }

    public Appointment createAppointment(Appointment appointment) {
        appointment.setStatus("SCHEDULED");
        Appointment save=appointmentRepo.save(appointment);

        AppointmentEvent event=AppointmentEvent.newBuilder()
                .setAppointmentId(save.getId().toString())
                .setPatientId(save.getPatientId())
                .setDoctorId(save.getDoctorId())
                .setStatus(save.getStatus())
                .setAppointmentTime(save.getAppointmentTime().toString())
                .setMessage("Appointment booked with Doctor ID " + save.getDoctorId())
                .build();

        kafkaProducer.sendAppointmentEvent(event);
        return save;

    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    public List<Appointment> getByPatientId(String patientId) {
        return appointmentRepo.findByPatientId(patientId);
    }

    public List<Appointment> getByDoctorId(String doctorId) {
        return appointmentRepo.findByDoctorId(doctorId);
    }

    public Appointment updateStatus(UUID id, String status) {
        Appointment appointment=appointmentRepo.findById(id)
                .orElseThrow(()->new RuntimeException("appointment not found"));
        appointment.setStatus(status);
        Appointment updated= appointmentRepo.save(appointment);
        AppointmentEvent event=AppointmentEvent.newBuilder()
                .setAppointmentId(updated.getId().toString())
                .setPatientId(updated.getPatientId())
                .setDoctorId(updated.getDoctorId())
                .setStatus(updated.getStatus())
                .setAppointmentTime(updated.getAppointmentTime().toString())
                .setMessage("Appointment status updated to " + updated.getStatus())
                .build();
        kafkaProducer.sendAppointmentEvent(event);

        return updated;
    }

    public Long getTodaysAppointments() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(23, 59, 59);

        return appointmentRepo.countByAppointmentTimeBetween(start, end);
    }

    public Long getMonthlyAppointments() {
       LocalDate  today = LocalDate.now();
       LocalDate first=today.withDayOfMonth(1);
       LocalDate last=today.withDayOfMonth(today.lengthOfMonth());

       LocalDateTime start = first.atStartOfDay();
       LocalDateTime end = last.atTime(23, 59, 59);
       return appointmentRepo.countByAppointmentTimeBetween(start, end);
    }

    public Long getAppointmentCountByStatus(String status) {
        return appointmentRepo.countByStatusIgnoreCase(status);
    }
}
