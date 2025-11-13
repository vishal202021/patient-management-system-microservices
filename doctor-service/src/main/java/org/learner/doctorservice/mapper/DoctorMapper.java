package org.learner.doctorservice.mapper;

import org.learner.doctorservice.dto.DoctorRequestDto;
import org.learner.doctorservice.dto.DoctorResponseDTO;
import org.learner.doctorservice.model.Doctor;

public class DoctorMapper {
    public static DoctorResponseDTO toDTO(Doctor doctor){
        DoctorResponseDTO doctorResponseDTO = new DoctorResponseDTO();
        doctorResponseDTO.setId(doctor.getId().toString());
        doctorResponseDTO.setName(doctor.getName());
        doctorResponseDTO.setEmail(doctor.getEmail());
        doctorResponseDTO.setPhone(doctor.getPhone());
        doctorResponseDTO.setSpecialization( doctor.getSpecialization());
        doctorResponseDTO.setAvailability(doctor.getAvailability());
        doctorResponseDTO.setActive(doctor.isActive());
        return doctorResponseDTO;
    }

    public static Doctor toDoctor(DoctorRequestDto doctorRequestDto){
        Doctor doctor = new Doctor();
        doctor.setName(doctorRequestDto.getName());
        doctor.setEmail(doctorRequestDto.getEmail());
        doctor.setPhone(doctorRequestDto.getPhone());
        doctor.setSpecialization(doctorRequestDto.getSpecialization());
        doctor.setAvailability(doctorRequestDto.getAvailability());
        doctor.setActive(doctorRequestDto.isActive());
        return doctor;
    }
}
