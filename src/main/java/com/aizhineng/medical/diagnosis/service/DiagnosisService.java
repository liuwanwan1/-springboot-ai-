package com.aizhineng.medical.diagnosis.service;

import com.aizhineng.medical.audit.AuditEventType;
import com.aizhineng.medical.audit.AuditService;
import com.aizhineng.medical.common.BusinessException;
import com.aizhineng.medical.diagnosis.ai.AiDiagnosisProvider;
import com.aizhineng.medical.diagnosis.dto.DiagnosisResponse;
import com.aizhineng.medical.diagnosis.dto.ReviewDiagnosisRequest;
import com.aizhineng.medical.diagnosis.dto.SubmitDiagnosisRequest;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisInput;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisPrediction;
import com.aizhineng.medical.diagnosis.model.DiagnosisCase;
import com.aizhineng.medical.diagnosis.model.Patient;
import com.aizhineng.medical.diagnosis.repository.DiagnosisCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class DiagnosisService {
    private final DiagnosisCaseRepository diagnosisCaseRepository;
    private final PatientService patientService;
    private final AiDiagnosisProvider aiDiagnosisProvider;
    private final AuditService auditService;
    private final Clock clock;

    @Autowired
    public DiagnosisService(DiagnosisCaseRepository diagnosisCaseRepository, PatientService patientService,
                            AiDiagnosisProvider aiDiagnosisProvider, AuditService auditService) {
        this(diagnosisCaseRepository, patientService, aiDiagnosisProvider, auditService, Clock.systemDefaultZone());
    }

    DiagnosisService(DiagnosisCaseRepository diagnosisCaseRepository, PatientService patientService,
                     AiDiagnosisProvider aiDiagnosisProvider, AuditService auditService, Clock clock) {
        this.diagnosisCaseRepository = diagnosisCaseRepository;
        this.patientService = patientService;
        this.aiDiagnosisProvider = aiDiagnosisProvider;
        this.auditService = auditService;
        this.clock = clock;
    }

    @Transactional
    public DiagnosisResponse submit(SubmitDiagnosisRequest request) {
        Patient patient = patientService.getEntity(request.patientId());
        List<String> symptoms = normalizeSymptoms(request.symptoms());
        Map<String, BigDecimal> indicators = normalizeIndicators(request.indicators());
        DiagnosisCase diagnosisCase = new DiagnosisCase(
                generateCaseNo(),
                patient,
                requireText(request.chiefComplaint(), "主诉不能为空"),
                symptoms,
                indicators
        );

        AiDiagnosisPrediction prediction = aiDiagnosisProvider.diagnose(new AiDiagnosisInput(
                patient.getId(),
                patient.getGender(),
                patient.getBirthDate(),
                diagnosisCase.getChiefComplaint(),
                symptoms,
                indicators
        ));
        diagnosisCase.applyPrediction(aiDiagnosisProvider.providerName(), prediction);

        DiagnosisCase saved = diagnosisCaseRepository.save(diagnosisCase);
        auditService.record(AuditEventType.DIAGNOSIS_SUBMITTED, "system", "DiagnosisCase", saved.getId().toString(), saved.getCaseNo());
        return DiagnosisResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public DiagnosisResponse get(Long id) {
        DiagnosisCase diagnosisCase = getEntity(id);
        auditService.record(AuditEventType.DIAGNOSIS_VIEWED, "system", "DiagnosisCase", id.toString(), diagnosisCase.getCaseNo());
        return DiagnosisResponse.from(diagnosisCase);
    }

    @Transactional(readOnly = true)
    public Page<DiagnosisResponse> list(Long patientId, Pageable pageable) {
        Page<DiagnosisCase> page = patientId == null
                ? diagnosisCaseRepository.findAll(pageable)
                : diagnosisCaseRepository.findByPatientId(patientId, pageable);
        return page.map(DiagnosisResponse::from);
    }

    @Transactional
    public DiagnosisResponse review(Long id, ReviewDiagnosisRequest request) {
        DiagnosisCase diagnosisCase = getEntity(id);
        diagnosisCase.review(
                requireText(request.confirmedDisease(), "复核诊断不能为空"),
                requireText(request.reviewer(), "复核医生不能为空")
        );
        return DiagnosisResponse.from(diagnosisCase);
    }

    private DiagnosisCase getEntity(Long id) {
        return diagnosisCaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("DIAGNOSIS_NOT_FOUND", "诊断记录不存在", HttpStatus.NOT_FOUND));
    }

    private String generateCaseNo() {
        String date = LocalDate.now(clock).format(DateTimeFormatter.BASIC_ISO_DATE);
        for (int i = 0; i < 20; i++) {
            String candidate = "D" + date + String.format(Locale.ROOT, "%06d", ThreadLocalRandom.current().nextInt(1_000_000));
            if (diagnosisCaseRepository.findByCaseNo(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new BusinessException("DIAGNOSIS_NO_GENERATION_FAILED", "诊断编号生成失败");
    }

    private static List<String> normalizeSymptoms(List<String> symptoms) {
        if (symptoms == null) {
            return List.of();
        }
        return symptoms.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
    }

    private static Map<String, BigDecimal> normalizeIndicators(Map<String, BigDecimal> indicators) {
        if (indicators == null || indicators.isEmpty()) {
            return Map.of();
        }
        Map<String, BigDecimal> normalized = new LinkedHashMap<>();
        indicators.forEach((key, value) -> {
            if (key != null && !key.isBlank() && value != null) {
                normalized.put(key.trim().toLowerCase(Locale.ROOT), value);
            }
        });
        return normalized;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", message);
        }
        return value.trim();
    }
}
