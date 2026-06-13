package com.aizhineng.medical.analytics.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aizhineng.medical.analytics.dto.AnalyticsDashboardResponse;
import com.aizhineng.medical.analytics.dto.AnalyticsQuery;
import com.aizhineng.medical.analytics.dto.RiskDistributionDto;
import com.aizhineng.medical.analytics.dto.TrendSeriesDto;
import com.aizhineng.medical.analytics.model.DiagnosisAnalyticsRecord;
import com.aizhineng.medical.analytics.model.RiskLevel;
import com.aizhineng.medical.analytics.repository.AnalyticsDiagnosisRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class AnalyticsServiceTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-06-13T00:00:00Z"),
            ZoneOffset.UTC
    );

    @Test
    void dashboardAggregatesOverviewRiskTrendsAndAiHitRate() {
        List<DiagnosisAnalyticsRecord> records = List.of(
                new DiagnosisAnalyticsRecord(
                        "D-1",
                        LocalDate.of(2026, 6, 11),
                        RiskLevel.HIGH,
                        "Hypertension",
                        List.of("Headache", "Dizziness"),
                        true,
                        true,
                        "Emergency"
                ),
                new DiagnosisAnalyticsRecord(
                        "D-2",
                        LocalDate.of(2026, 6, 12),
                        RiskLevel.LOW,
                        "Diabetes",
                        List.of("Thirst"),
                        true,
                        false,
                        "Outpatient"
                ),
                new DiagnosisAnalyticsRecord(
                        "D-3",
                        LocalDate.of(2026, 6, 13),
                        RiskLevel.CRITICAL,
                        "Flu",
                        List.of("Fever", "Headache"),
                        false,
                        false,
                        "Emergency"
                )
        );
        AnalyticsDiagnosisRepository repository = (startDate, endDate) -> records;
        AnalyticsService service = new AnalyticsService(List.of(repository), FIXED_CLOCK);

        AnalyticsQuery query = service.createQuery(
                LocalDate.of(2026, 6, 11),
                LocalDate.of(2026, 6, 13),
                null
        );
        AnalyticsDashboardResponse dashboard = service.getDashboard(query, 5);

        assertEquals(3, dashboard.overview().totalDiagnoses());
        assertEquals(2, dashboard.overview().highRiskDiagnoses());
        assertEquals(0.6667d, dashboard.overview().highRiskRate(), 0.0001d);
        assertEquals(2, dashboard.overview().aiAssistedDiagnoses());
        assertEquals(3, dashboard.overview().uniqueDiseases());
        assertEquals(4, dashboard.overview().uniqueSymptoms());
        assertEquals(1.0d, dashboard.overview().averageDailyDiagnoses(), 0.0001d);

        assertEquals(5, dashboard.riskDistribution().size());
        assertEquals(1, riskCount(dashboard.riskDistribution(), RiskLevel.CRITICAL));
        assertEquals(1, riskCount(dashboard.riskDistribution(), RiskLevel.HIGH));
        assertEquals(1, riskCount(dashboard.riskDistribution(), RiskLevel.LOW));

        TrendSeriesDto hypertension = series(dashboard.diseaseTrends(), "Hypertension");
        assertEquals(1, hypertension.total());
        assertEquals(3, hypertension.points().size());
        assertEquals(1, hypertension.points().get(0).count());
        assertEquals(0, hypertension.points().get(1).count());
        assertEquals(0, hypertension.points().get(2).count());

        TrendSeriesDto headache = series(dashboard.symptomTrends(), "Headache");
        assertEquals(2, headache.total());
        assertEquals(1, headache.points().get(0).count());
        assertEquals(0, headache.points().get(1).count());
        assertEquals(1, headache.points().get(2).count());

        assertEquals(2, dashboard.aiHitRate().aiAssistedDiagnoses());
        assertEquals(1, dashboard.aiHitRate().aiHitDiagnoses());
        assertEquals(1, dashboard.aiHitRate().aiMissedDiagnoses());
        assertEquals(0.5d, dashboard.aiHitRate().hitRate(), 0.0001d);
        assertEquals(0.6667d, dashboard.aiHitRate().coverageRate(), 0.0001d);
    }

    @Test
    void dashboardReturnsStableEmptyShapeWithoutRepository() {
        AnalyticsService service = new AnalyticsService(List.of(), FIXED_CLOCK);

        AnalyticsDashboardResponse dashboard = service.getDashboard(service.createQuery(null, null, null), null);

        assertEquals(LocalDate.of(2026, 5, 15), dashboard.range().startDate());
        assertEquals(LocalDate.of(2026, 6, 13), dashboard.range().endDate());
        assertEquals(30, dashboard.range().days());
        assertEquals(0, dashboard.overview().totalDiagnoses());
        assertEquals(5, dashboard.riskDistribution().size());
        assertEquals(0, dashboard.aiHitRate().daily().stream().mapToLong(point -> point.assistedCount()).sum());
    }

    @Test
    void queryRejectsStartDateAfterEndDate() {
        AnalyticsService service = new AnalyticsService(List.of(), FIXED_CLOCK);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createQuery(LocalDate.of(2026, 6, 14), LocalDate.of(2026, 6, 13), null)
        );
    }

    private static long riskCount(List<RiskDistributionDto> distribution, RiskLevel riskLevel) {
        return distribution.stream()
                .filter(item -> item.riskLevel().equals(riskLevel.name()))
                .findFirst()
                .orElseThrow()
                .count();
    }

    private static TrendSeriesDto series(List<TrendSeriesDto> series, String name) {
        return series.stream()
                .filter(item -> item.name().equals(name))
                .findFirst()
                .orElseThrow();
    }
}
