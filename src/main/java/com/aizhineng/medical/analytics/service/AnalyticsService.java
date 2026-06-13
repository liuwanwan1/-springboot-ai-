package com.aizhineng.medical.analytics.service;

import com.aizhineng.medical.analytics.dto.AiHitRateDto;
import com.aizhineng.medical.analytics.dto.AiHitRatePointDto;
import com.aizhineng.medical.analytics.dto.AnalyticsDashboardResponse;
import com.aizhineng.medical.analytics.dto.AnalyticsQuery;
import com.aizhineng.medical.analytics.dto.DiagnosisOverviewDto;
import com.aizhineng.medical.analytics.dto.RiskDistributionDto;
import com.aizhineng.medical.analytics.dto.TrendPointDto;
import com.aizhineng.medical.analytics.dto.TrendSeriesDto;
import com.aizhineng.medical.analytics.model.DiagnosisAnalyticsRecord;
import com.aizhineng.medical.analytics.model.RiskLevel;
import com.aizhineng.medical.analytics.repository.AnalyticsDiagnosisRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {
    private static final int DEFAULT_TREND_LIMIT = 5;
    private static final int MAX_TREND_LIMIT = 20;
    private static final List<RiskLevel> RISK_ORDER = List.of(
            RiskLevel.CRITICAL,
            RiskLevel.HIGH,
            RiskLevel.MEDIUM,
            RiskLevel.LOW,
            RiskLevel.UNKNOWN
    );

    private final List<AnalyticsDiagnosisRepository> repositories;
    private final Clock clock;

    @Autowired
    public AnalyticsService(List<AnalyticsDiagnosisRepository> repositories) {
        this(repositories, Clock.systemDefaultZone());
    }

    AnalyticsService(List<AnalyticsDiagnosisRepository> repositories, Clock clock) {
        this.repositories = repositories == null ? List.of() : List.copyOf(repositories);
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public AnalyticsQuery createQuery(LocalDate startDate, LocalDate endDate, Integer days) {
        return AnalyticsQuery.from(startDate, endDate, days, clock);
    }

    public AnalyticsDashboardResponse getDashboard(AnalyticsQuery query, Integer trendLimit) {
        List<DiagnosisAnalyticsRecord> records = loadRecords(query);
        int normalizedTrendLimit = normalizeTrendLimit(trendLimit);
        return new AnalyticsDashboardResponse(
                Instant.now(clock),
                query.toDateRangeDto(),
                buildOverview(records, query),
                buildRiskDistribution(records),
                buildDiseaseTrends(records, query, normalizedTrendLimit),
                buildSymptomTrends(records, query, normalizedTrendLimit),
                buildAiHitRate(records, query)
        );
    }

    public DiagnosisOverviewDto getDiagnosisOverview(AnalyticsQuery query) {
        return buildOverview(loadRecords(query), query);
    }

    public List<RiskDistributionDto> getRiskDistribution(AnalyticsQuery query) {
        return buildRiskDistribution(loadRecords(query));
    }

    public List<TrendSeriesDto> getDiseaseTrends(AnalyticsQuery query, Integer limit) {
        return buildDiseaseTrends(loadRecords(query), query, normalizeTrendLimit(limit));
    }

    public List<TrendSeriesDto> getSymptomTrends(AnalyticsQuery query, Integer limit) {
        return buildSymptomTrends(loadRecords(query), query, normalizeTrendLimit(limit));
    }

    public AiHitRateDto getAiHitRate(AnalyticsQuery query) {
        return buildAiHitRate(loadRecords(query), query);
    }

    private List<DiagnosisAnalyticsRecord> loadRecords(AnalyticsQuery query) {
        if (repositories.isEmpty()) {
            return List.of();
        }
        return repositories.stream()
                .filter(Objects::nonNull)
                .flatMap(repository -> {
                    List<DiagnosisAnalyticsRecord> records = repository.findBetween(query.startDate(), query.endDate());
                    return records == null ? Stream.empty() : records.stream();
                })
                .filter(Objects::nonNull)
                .filter(record -> isWithinRange(record, query))
                .toList();
    }

    private DiagnosisOverviewDto buildOverview(List<DiagnosisAnalyticsRecord> records, AnalyticsQuery query) {
        long total = records.size();
        long highRisk = records.stream()
                .filter(record -> record.riskLevel().isHighRisk())
                .count();
        long aiAssisted = records.stream()
                .filter(DiagnosisAnalyticsRecord::aiAssisted)
                .count();
        long uniqueDiseases = records.stream()
                .map(DiagnosisAnalyticsRecord::diseaseName)
                .filter(AnalyticsService::hasText)
                .distinct()
                .count();
        long uniqueSymptoms = records.stream()
                .flatMap(record -> record.symptoms().stream())
                .filter(AnalyticsService::hasText)
                .distinct()
                .count();

        return new DiagnosisOverviewDto(
                total,
                highRisk,
                rate(highRisk, total),
                aiAssisted,
                rate(aiAssisted, total),
                uniqueDiseases,
                uniqueSymptoms,
                round((double) total / query.days())
        );
    }

    private List<RiskDistributionDto> buildRiskDistribution(List<DiagnosisAnalyticsRecord> records) {
        Map<RiskLevel, Long> counts = new EnumMap<>(RiskLevel.class);
        for (RiskLevel riskLevel : RiskLevel.values()) {
            counts.put(riskLevel, 0L);
        }
        records.forEach(record -> counts.merge(record.riskLevel(), 1L, Long::sum));

        long total = records.size();
        return RISK_ORDER.stream()
                .map(riskLevel -> new RiskDistributionDto(
                        riskLevel.name(),
                        riskLevel.label(),
                        counts.getOrDefault(riskLevel, 0L),
                        rate(counts.getOrDefault(riskLevel, 0L), total)
                ))
                .toList();
    }

    private List<TrendSeriesDto> buildDiseaseTrends(
            List<DiagnosisAnalyticsRecord> records,
            AnalyticsQuery query,
            int limit
    ) {
        return buildTrends(records, query, record -> Stream.of(record.diseaseName()), limit);
    }

    private List<TrendSeriesDto> buildSymptomTrends(
            List<DiagnosisAnalyticsRecord> records,
            AnalyticsQuery query,
            int limit
    ) {
        return buildTrends(records, query, record -> record.symptoms().stream(), limit);
    }

    private List<TrendSeriesDto> buildTrends(
            List<DiagnosisAnalyticsRecord> records,
            AnalyticsQuery query,
            Function<DiagnosisAnalyticsRecord, Stream<String>> itemExtractor,
            int limit
    ) {
        Map<String, Long> totals = new HashMap<>();
        Map<TrendKey, Long> countsByDate = new HashMap<>();

        for (DiagnosisAnalyticsRecord record : records) {
            itemExtractor.apply(record)
                    .filter(AnalyticsService::hasText)
                    .map(String::trim)
                    .distinct()
                    .forEach(name -> {
                        totals.merge(name, 1L, Long::sum);
                        countsByDate.merge(new TrendKey(name, record.diagnosedAt()), 1L, Long::sum);
                    });
        }

        List<String> topNames = totals.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();

        List<LocalDate> dates = datesBetween(query);
        return topNames.stream()
                .map(name -> new TrendSeriesDto(
                        name,
                        totals.getOrDefault(name, 0L),
                        dates.stream()
                                .map(date -> new TrendPointDto(
                                        date,
                                        countsByDate.getOrDefault(new TrendKey(name, date), 0L)
                                ))
                                .toList()
                ))
                .toList();
    }

    private AiHitRateDto buildAiHitRate(List<DiagnosisAnalyticsRecord> records, AnalyticsQuery query) {
        long total = records.size();
        long assisted = records.stream()
                .filter(DiagnosisAnalyticsRecord::aiAssisted)
                .count();
        long hits = records.stream()
                .filter(DiagnosisAnalyticsRecord::aiAssisted)
                .filter(DiagnosisAnalyticsRecord::aiHit)
                .count();

        Map<LocalDate, DailyAiCounts> dailyCounts = new HashMap<>();
        for (DiagnosisAnalyticsRecord record : records) {
            if (!record.aiAssisted()) {
                continue;
            }
            DailyAiCounts counts = dailyCounts.computeIfAbsent(record.diagnosedAt(), ignored -> new DailyAiCounts());
            counts.assisted++;
            if (record.aiHit()) {
                counts.hits++;
            }
        }

        List<AiHitRatePointDto> daily = datesBetween(query).stream()
                .map(date -> {
                    DailyAiCounts counts = dailyCounts.getOrDefault(date, new DailyAiCounts());
                    return new AiHitRatePointDto(date, counts.assisted, counts.hits, rate(counts.hits, counts.assisted));
                })
                .toList();

        return new AiHitRateDto(
                assisted,
                hits,
                assisted - hits,
                rate(hits, assisted),
                rate(assisted, total),
                daily
        );
    }

    private static boolean isWithinRange(DiagnosisAnalyticsRecord record, AnalyticsQuery query) {
        LocalDate diagnosedAt = record.diagnosedAt();
        return diagnosedAt != null
                && !diagnosedAt.isBefore(query.startDate())
                && !diagnosedAt.isAfter(query.endDate());
    }

    private static List<LocalDate> datesBetween(AnalyticsQuery query) {
        return query.startDate()
                .datesUntil(query.endDate().plusDays(1))
                .toList();
    }

    private static int normalizeTrendLimit(Integer limit) {
        if (limit == null) {
            return DEFAULT_TREND_LIMIT;
        }
        return Math.max(1, Math.min(MAX_TREND_LIMIT, limit));
    }

    private static double rate(long numerator, long denominator) {
        if (denominator == 0) {
            return 0.0d;
        }
        return round((double) numerator / denominator);
    }

    private static double round(double value) {
        return Math.round(value * 10_000d) / 10_000d;
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private record TrendKey(String name, LocalDate date) {
    }

    private static final class DailyAiCounts {
        private long assisted;
        private long hits;
    }
}
