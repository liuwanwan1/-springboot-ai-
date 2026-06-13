package com.aizhineng.medical.diagnosis.dto;

import com.aizhineng.medical.analytics.model.RiskLevel;
import com.aizhineng.medical.diagnosis.model.DiagnosisCase;
import com.aizhineng.medical.diagnosis.model.DiagnosisStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record DiagnosisResponse(
        Long id,
        String caseNo,
        PatientResponse patient,
        String chiefComplaint,
        List<String> symptoms,
        Map<String, BigDecimal> indicators,
        String department,
        String predictedDisease,
        RiskLevel riskLevel,
        BigDecimal confidenceScore,
        String aiProvider,
        String modelVersion,
        List<String> differentialDiagnoses,
        List<String> recommendations,
        DiagnosisStatus status,
        String confirmedDisease,
        String reviewer,
        Instant reviewedAt,
        boolean aiHit,
        Instant createdAt
) {
    public static DiagnosisResponse from(DiagnosisCase diagnosisCase) {
        return new DiagnosisResponse(
                diagnosisCase.getId(),
                diagnosisCase.getCaseNo(),
                PatientResponse.from(diagnosisCase.getPatient()),
                diagnosisCase.getChiefComplaint(),
                diagnosisCase.getSymptoms(),
                diagnosisCase.getIndicators(),
                diagnosisCase.getDepartment(),
                diagnosisCase.getPredictedDisease(),
                diagnosisCase.getRiskLevel(),
                diagnosisCase.getConfidenceScore(),
                diagnosisCase.getAiProvider(),
                diagnosisCase.getModelVersion(),
                diagnosisCase.getDifferentialDiagnoses(),
                diagnosisCase.getRecommendations(),
                diagnosisCase.getStatus(),
                diagnosisCase.getConfirmedDisease(),
                diagnosisCase.getReviewer(),
                diagnosisCase.getReviewedAt(),
                diagnosisCase.isAiHit(),
                diagnosisCase.getCreatedAt()
        );
    }
}
