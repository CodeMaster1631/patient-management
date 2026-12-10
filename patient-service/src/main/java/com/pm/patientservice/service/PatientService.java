package com.pm.patientservice.service;

import com.pm.patientservice.dto.PatientRequestDto;
import com.pm.patientservice.dto.PatientResponseDto;
import com.pm.patientservice.exception.EmailAlreadyExistsException;
import com.pm.patientservice.exception.PatientNotFoundException;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repo.PatientRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {
    @Autowired
    private PatientRepo patientRepo;

    public List<PatientResponseDto> getPatients() {
        List<Patient> patients = patientRepo.findAll();
        return patients
                .stream()
                .map(PatientMapper::toDto)
                .toList();
    }

    public PatientResponseDto createPatient(PatientRequestDto requestDto) {
        if (patientRepo.existsByEmail(requestDto.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists: " + requestDto.getEmail());
        }
        Patient patient = PatientMapper.toEntity(requestDto);
        Patient savedPatient = patientRepo.save(patient);
        return PatientMapper.toDto(savedPatient);
    }

    public PatientResponseDto updatePatient(UUID id, PatientRequestDto requestDto) {
        Patient existingPatient = patientRepo.findById(id).orElseThrow(
                () -> new PatientNotFoundException("Patient not found with id: " + id)
        );

        if (patientRepo.existsByEmailAndIdNot(requestDto.getEmail(), id)) {
            throw new EmailAlreadyExistsException("Email already exists: " + requestDto.getEmail());
        }

        existingPatient.setName(requestDto.getName());
        existingPatient.setEmail(requestDto.getEmail());
        existingPatient.setAddress(requestDto.getAddress());
        existingPatient.setDateOfBirth(LocalDate.parse(requestDto.getDateOfBirth()));

        Patient updatedPatient = patientRepo.save(existingPatient);
        return PatientMapper.toDto(updatedPatient);
    }

    public void deletePatient(UUID id) {
        if (!patientRepo.existsById(id)) {
            throw new PatientNotFoundException("Patient not found with id: " + id);
        }
        patientRepo.deleteById(id);
    }
}
