package org.learner.doctorservice.service;

import org.learner.doctorservice.dto.DoctorRequestDto;
import org.learner.doctorservice.dto.DoctorResponseDTO;
import org.learner.doctorservice.exception.DoctorNotFoundException;
import org.learner.doctorservice.exception.EmailAlreadyExistsException;
import org.learner.doctorservice.exception.ResourceNotFoundException;
import org.learner.doctorservice.mapper.DoctorMapper;
import org.learner.doctorservice.model.Doctor;
import org.learner.doctorservice.repo.DoctorRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DoctorService {

    private final DoctorRepo doctorRepo;

    @Autowired
    public DoctorService(DoctorRepo doctorRepo) {
        this.doctorRepo = doctorRepo;
    }

    public List<DoctorResponseDTO> getAllDoctors() {

        List<Doctor> doctors=doctorRepo.findAll();

        if(doctors.isEmpty()){
            throw new ResourceNotFoundException("No doctors found");
        }

       return doctors.stream()
               .map(DoctorMapper::toDTO)
               .toList();
    }

    public DoctorResponseDTO getDoctorById(UUID id) {
        DoctorResponseDTO dto = doctorRepo.findById(id)
               .map(DoctorMapper::toDTO)
               .orElseThrow(()->new DoctorNotFoundException("Doctor not found with id: "+id));
        return dto;
    }


    public DoctorResponseDTO createDoctor(DoctorRequestDto doctorRequestDto) {
        if(doctorRepo.existsByEmail(doctorRequestDto.getEmail())){
            throw new EmailAlreadyExistsException("A doctor with this email already exists " + doctorRequestDto.getEmail());
        }
        Doctor newDoctor=doctorRepo.save(DoctorMapper.toDoctor(doctorRequestDto));
        return DoctorMapper.toDTO(newDoctor);
    }


    public void deleteDoctorById(UUID id) {
        doctorRepo.deleteById(id);
    }

    public DoctorResponseDTO updateDoctor(UUID id, DoctorRequestDto doctorRequestDto) {
        Doctor doctor=doctorRepo.findById(id).orElseThrow(
                ()->new DoctorNotFoundException("Doctor not found with id: "+id)
        );
        if(doctorRepo.existsByEmailAndIdNot(doctorRequestDto.getEmail(),id)){
            throw new EmailAlreadyExistsException("A doctor with this email already exists " + doctorRequestDto.getEmail());
        }
        doctor.setName(doctorRequestDto.getName());
        doctor.setEmail(doctorRequestDto.getEmail());
        doctor.setPhone(doctorRequestDto.getPhone());
        doctor.setSpecialization( doctorRequestDto.getSpecialization());
        doctor.setAvailability(doctorRequestDto.getAvailability());
        doctor.setActive(doctorRequestDto.isActive());
        doctorRepo.save(doctor);
        return DoctorMapper.toDTO(doctor);
    }

    public List<DoctorResponseDTO> searchDoctor(String query) {
        List<Doctor> doctors=doctorRepo.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrSpecializationContainingIgnoreCase
                (query,query,query);
        List<DoctorResponseDTO> responseDTOS=new ArrayList<>();
        if(doctors.isEmpty()){
            throw new ResourceNotFoundException("No doctors found");
        }
        return doctors.stream()
               .map(DoctorMapper::toDTO)
               .toList();
    }
}
