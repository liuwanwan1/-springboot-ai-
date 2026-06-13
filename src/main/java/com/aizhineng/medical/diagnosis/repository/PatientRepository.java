package com.aizhineng.medical.diagnosis.repository;

import com.aizhineng.medical.diagnosis.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    boolean existsByPatientNo(String patientNo);

    boolean existsByIdentityNo(String identityNo);

    Optional<Patient> findByPatientNo(String patientNo);
}
