package org.learner.doctorservice.controller;

import jakarta.validation.groups.Default;
import lombok.Builder;
import org.learner.doctorservice.dto.DoctorRequestDto;
import org.learner.doctorservice.dto.DoctorResponseDTO;
import org.learner.doctorservice.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

    private final DoctorService doctorService;

    @Autowired
    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public ResponseEntity<List<DoctorResponseDTO>> getAllDoctors() {
        List<DoctorResponseDTO> doctorResponseDTOS=doctorService.getAllDoctors();
        return ResponseEntity.ok().body(doctorResponseDTOS);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponseDTO> getDoctorById(UUID id) {
        DoctorResponseDTO doctorResponseDTO=doctorService.getDoctorById(id);
        return ResponseEntity.ok().body(doctorResponseDTO);
    }

    @PostMapping
    public ResponseEntity<DoctorResponseDTO> createDoctor( @Validated({Default.class})@RequestBody DoctorRequestDto doctorRequestDto) {
        DoctorResponseDTO doctorResponseDTO=doctorService.createDoctor(doctorRequestDto);
        return ResponseEntity.ok().body(doctorResponseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctorById(@PathVariable UUID id) {
        doctorService.deleteDoctorById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<DoctorResponseDTO> updateDoctor(@PathVariable UUID id, @Validated({Default.class})@RequestBody DoctorRequestDto doctorRequestDto) {
        DoctorResponseDTO doctorResponseDTO=doctorService.updateDoctor(id,doctorRequestDto);
        return ResponseEntity.ok().body(doctorResponseDTO);
    }

    @GetMapping("/search")
    public ResponseEntity<List<DoctorResponseDTO>> searchDoctor(@RequestParam("query") String query){
        List<DoctorResponseDTO> responseDTOS=doctorService.searchDoctor(query);
        return ResponseEntity.ok().body(responseDTOS);
    }
}
