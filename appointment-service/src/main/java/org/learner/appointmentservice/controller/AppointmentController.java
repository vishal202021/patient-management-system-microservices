package org.learner.appointmentservice.controller;

import org.learner.appointmentservice.model.Appointment;
import org.learner.appointmentservice.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;
    @Autowired
    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(@RequestBody Appointment appointment){
       Appointment appointment1=appointmentService.createAppointment(appointment);
       return ResponseEntity.ok().body(appointment1);
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments(){
        List<Appointment> appointments=appointmentService.getAllAppointments();
        return ResponseEntity.ok().body(appointments);
    }

    @GetMapping("/patient/{id}")
    public ResponseEntity<List<Appointment>> getByPatientId(@PathVariable("id") String patientId){
        List<Appointment> appointments=appointmentService.getByPatientId(patientId);
        return ResponseEntity.ok().body(appointments);
    }

    @GetMapping("/doctor/{id}")
    public ResponseEntity<List<Appointment>> getByDoctorId(@PathVariable("id") String doctorId){
        List<Appointment> appointments=appointmentService.getByDoctorId(doctorId);
        return ResponseEntity.ok().body(appointments);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Appointment> updateStatus(@PathVariable UUID id, @RequestParam String status){
        Appointment appointment=appointmentService.updateStatus(id,status);
        return ResponseEntity.ok().body(appointment);
    }

    @GetMapping("/internal/today/count")
    public ResponseEntity<Long> getTodaysAppointments(){
        Long appointments=appointmentService.getTodaysAppointments();
        return ResponseEntity.ok().body(appointments);
    }

    @GetMapping("/internal/month/count")
    public ResponseEntity<Long> getMonthlyAppointments(){
        Long appointments=appointmentService.getMonthlyAppointments();
        return ResponseEntity.ok().body(appointments);
    }
    @GetMapping("/internal/status/{status}/count")
    public ResponseEntity<Long> getAppointmentCountByStatus(@PathVariable String status){
        Long appointments=appointmentService.getAppointmentCountByStatus(status);
        return ResponseEntity.ok().body(appointments);
    }

}
