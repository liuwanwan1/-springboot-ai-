package com.aizhineng.medical.diagnosis.repository;

import com.aizhineng.medical.diagnosis.model.DiagnosisCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DiagnosisCaseRepository extends JpaRepository<DiagnosisCase, Long> {
    Optional<DiagnosisCase> findByCaseNo(String caseNo);

    Page<DiagnosisCase> findByPatientId(Long patientId, Pageable pageable);

    List<DiagnosisCase> findByCreatedAtBetween(Instant start, Instant end);
}
