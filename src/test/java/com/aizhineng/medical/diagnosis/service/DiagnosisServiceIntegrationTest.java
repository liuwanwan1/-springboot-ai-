package com.aizhineng.medical.diagnosis.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.aizhineng.medical.analytics.model.RiskLevel;
import com.aizhineng.medical.diagnosis.dto.CreatePatientRequest;
import com.aizhineng.medical.diagnosis.dto.DiagnosisResponse;
import com.aizhineng.medical.diagnosis.dto.PatientResponse;
import com.aizhineng.medical.diagnosis.dto.ReviewDiagnosisRequest;
import com.aizhineng.medical.diagnosis.dto.SubmitDiagnosisRequest;
import com.aizhineng.medical.diagnosis.model.DiagnosisStatus;
import com.aizhineng.medical.diagnosis.model.Gender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@ActiveProfiles("test")
@SpringBootTest
class DiagnosisServiceIntegrationTest {

    @Autowired
    private PatientService patientService;

    @Autowired
    private DiagnosisService diagnosisService;

    @Test
    void submitsAndReviewsDiagnosisCase() {
        PatientResponse patient = patientService.create(new CreatePatientRequest(
                "Alice Chen",
                Gender.FEMALE,
                null,
                "13800000000",
                "ID-DIAGNOSIS-001",
                null,
                "Hypertension"
        ));

        DiagnosisResponse submitted = diagnosisService.submit(new SubmitDiagnosisRequest(
                patient.id(),
                "Severe chest pain",
                List.of("Chest pain"),
                Map.of("troponin", new BigDecimal("0.07"))
        ));

        assertNotNull(submitted.id());
        assertEquals("Acute coronary syndrome", submitted.predictedDisease());
        assertEquals(RiskLevel.CRITICAL, submitted.riskLevel());
        assertEquals(DiagnosisStatus.PENDING_REVIEW, submitted.status());

        DiagnosisResponse reviewed = diagnosisService.review(
                submitted.id(),
                new ReviewDiagnosisRequest("Acute coronary syndrome", "Dr. Li")
        );

        assertEquals(DiagnosisStatus.REVIEWED, reviewed.status());
        assertEquals("Dr. Li", reviewed.reviewer());
        assertEquals(true, reviewed.aiHit());
    }
}
