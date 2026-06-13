package com.aizhineng.medical.analytics.controller;

import com.aizhineng.medical.analytics.dto.AiHitRateDto;
import com.aizhineng.medical.analytics.dto.AnalyticsDashboardResponse;
import com.aizhineng.medical.analytics.dto.AnalyticsQuery;
import com.aizhineng.medical.analytics.dto.DiagnosisOverviewDto;
import com.aizhineng.medical.analytics.dto.RiskDistributionDto;
import com.aizhineng.medical.analytics.dto.TrendSeriesDto;
import com.aizhineng.medical.analytics.service.AnalyticsService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public AnalyticsDashboardResponse dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) Integer trendLimit
    ) {
        return analyticsService.getDashboard(query(startDate, endDate, days), trendLimit);
    }

    @GetMapping("/diagnosis-overview")
    public DiagnosisOverviewDto diagnosisOverview(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer days
    ) {
        return analyticsService.getDiagnosisOverview(query(startDate, endDate, days));
    }

    @GetMapping("/risk-distribution")
    public List<RiskDistributionDto> riskDistribution(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer days
    ) {
        return analyticsService.getRiskDistribution(query(startDate, endDate, days));
    }

    @GetMapping("/trends/diseases")
    public List<TrendSeriesDto> diseaseTrends(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) Integer limit
    ) {
        return analyticsService.getDiseaseTrends(query(startDate, endDate, days), limit);
    }

    @GetMapping("/trends/symptoms")
    public List<TrendSeriesDto> symptomTrends(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) Integer limit
    ) {
        return analyticsService.getSymptomTrends(query(startDate, endDate, days), limit);
    }

    @GetMapping("/ai-hit-rate")
    public AiHitRateDto aiHitRate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer days
    ) {
        return analyticsService.getAiHitRate(query(startDate, endDate, days));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleBadRequest(IllegalArgumentException exception) {
        return Map.of("message", exception.getMessage());
    }

    private AnalyticsQuery query(LocalDate startDate, LocalDate endDate, Integer days) {
        return analyticsService.createQuery(startDate, endDate, days);
    }
}
