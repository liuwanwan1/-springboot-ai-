package com.aizhineng.medical.analytics.repository;

import com.aizhineng.medical.analytics.model.DiagnosisAnalyticsRecord;
import java.time.LocalDate;
import java.util.List;

@FunctionalInterface
public interface AnalyticsDiagnosisRepository {
    List<DiagnosisAnalyticsRecord> findBetween(LocalDate startDate, LocalDate endDate);
}
