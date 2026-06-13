package com.aizhineng.medical.diagnosis.service;

import com.aizhineng.medical.audit.AuditEventType;
import com.aizhineng.medical.audit.AuditService;
import com.aizhineng.medical.common.BusinessException;
import com.aizhineng.medical.diagnosis.dto.CreatePatientRequest;
import com.aizhineng.medical.diagnosis.dto.PatientResponse;
import com.aizhineng.medical.diagnosis.model.Gender;
import com.aizhineng.medical.diagnosis.model.Patient;
import com.aizhineng.medical.diagnosis.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final AuditService auditService;
    private final Clock clock;

    @Autowired
    public PatientService(PatientRepository patientRepository, AuditService auditService) {
        this(patientRepository, auditService, Clock.systemDefaultZone());
    }

    PatientService(PatientRepository patientRepository, AuditService auditService, Clock clock) {
        this.patientRepository = patientRepository;
        this.auditService = auditService;
        this.clock = clock;
    }

    @Transactional
    public PatientResponse create(CreatePatientRequest request) {
        String identityNo = normalizeNullable(request.identityNo());
        if (identityNo != null && patientRepository.existsByIdentityNo(identityNo)) {
            throw new BusinessException("PATIENT_IDENTITY_EXISTS", "患者证件号已存在");
        }

        Patient patient = new Patient(
                generatePatientNo(),
                requireText(request.name(), "患者姓名不能为空"),
                request.gender() == null ? Gender.UNKNOWN : request.gender(),
                request.birthDate(),
                normalizeNullable(request.phone()),
                identityNo,
                normalizeNullable(request.allergies()),
                normalizeNullable(request.chronicDiseases())
        );
        Patient saved = patientRepository.save(patient);
        auditService.record(AuditEventType.PATIENT_CREATED, "system", "Patient", saved.getId().toString(), saved.getPatientNo());
        return PatientResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Patient getEntity(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new BusinessException("PATIENT_NOT_FOUND", "患者不存在", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public PatientResponse get(Long id) {
        return PatientResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<PatientResponse> list(Pageable pageable) {
        return patientRepository.findAll(pageable).map(PatientResponse::from);
    }

    private String generatePatientNo() {
        String date = LocalDate.now(clock).format(DateTimeFormatter.BASIC_ISO_DATE);
        for (int i = 0; i < 20; i++) {
            String candidate = "P" + date + String.format(Locale.ROOT, "%06d", ThreadLocalRandom.current().nextInt(1_000_000));
            if (!patientRepository.existsByPatientNo(candidate)) {
                return candidate;
            }
        }
        throw new BusinessException("PATIENT_NO_GENERATION_FAILED", "患者编号生成失败");
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", message);
        }
        return value.trim();
    }

    private static String normalizeNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
