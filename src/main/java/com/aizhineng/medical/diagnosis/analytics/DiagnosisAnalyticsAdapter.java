package com.aizhineng.medical.diagnosis.analytics;

import com.aizhineng.medical.analytics.model.DiagnosisAnalyticsRecord;
import com.aizhineng.medical.analytics.repository.AnalyticsDiagnosisRepository;
import com.aizhineng.medical.diagnosis.model.DiagnosisCase;
import com.aizhineng.medical.diagnosis.repository.DiagnosisCaseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Repository
public class DiagnosisAnalyticsAdapter implements AnalyticsDiagnosisRepository {
    private final DiagnosisCaseRepository diagnosisCaseRepository;

    public DiagnosisAnalyticsAdapter(DiagnosisCaseRepository diagnosisCaseRepository) {
        this.diagnosisCaseRepository = diagnosisCaseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiagnosisAnalyticsRecord> findBetween(LocalDate startDate, LocalDate endDate) {
        ZoneId zone = ZoneId.systemDefault();
        return diagnosisCaseRepository.findByCreatedAtBetween(
                        startDate.atStartOfDay(zone).toInstant(),
                        endDate.plusDays(1).atStartOfDay(zone).minusNanos(1).toInstant()
                )
                .stream()
                .map(this::toRecord)
                .toList();
    }

    private DiagnosisAnalyticsRecord toRecord(DiagnosisCase diagnosisCase) {
        LocalDate diagnosedAt = diagnosisCase.getCreatedAt() == null
                ? LocalDate.now()
                : diagnosisCase.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate();
        return new DiagnosisAnalyticsRecord(
                diagnosisCase.getCaseNo(),
                diagnosedAt,
                diagnosisCase.getRiskLevel(),
                diagnosisCase.getConfirmedDisease() == null ? diagnosisCase.getPredictedDisease() : diagnosisCase.getConfirmedDisease(),
                diagnosisCase.getSymptoms(),
                diagnosisCase.getAiProvider() != null,
                diagnosisCase.isAiHit(),
                diagnosisCase.getDepartment()
        );
    }
}
