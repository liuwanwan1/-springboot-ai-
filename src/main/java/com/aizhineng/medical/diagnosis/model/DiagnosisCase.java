package com.aizhineng.medical.diagnosis.model;

import com.aizhineng.medical.analytics.model.RiskLevel;
import com.aizhineng.medical.common.AuditableEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(
        name = "diagnosis_cases",
        uniqueConstraints = @UniqueConstraint(name = "uk_diagnosis_cases_case_no", columnNames = "case_no"))
public class DiagnosisCase extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_no", nullable = false, length = 48)
    private String caseNo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "chief_complaint", nullable = false, length = 512)
    private String chiefComplaint;

    @ElementCollection
    @CollectionTable(name = "diagnosis_case_symptoms", joinColumns = @JoinColumn(name = "diagnosis_case_id"))
    @Column(name = "symptom", length = 128)
    private List<String> symptoms = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "diagnosis_case_indicators", joinColumns = @JoinColumn(name = "diagnosis_case_id"))
    @MapKeyColumn(name = "indicator_name", length = 80)
    @Column(name = "indicator_value", precision = 12, scale = 4)
    private Map<String, BigDecimal> indicators = new LinkedHashMap<>();

    @Column(length = 80)
    private String department;

    @Column(name = "predicted_disease", nullable = false, length = 160)
    private String predictedDisease;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 16)
    private RiskLevel riskLevel = RiskLevel.UNKNOWN;

    @Column(name = "confidence_score", nullable = false, precision = 5, scale = 4)
    private BigDecimal confidenceScore = BigDecimal.ZERO;

    @Column(name = "ai_provider", nullable = false, length = 80)
    private String aiProvider;

    @Column(name = "model_version", length = 80)
    private String modelVersion;

    @ElementCollection
    @CollectionTable(name = "diagnosis_case_differentials", joinColumns = @JoinColumn(name = "diagnosis_case_id"))
    @Column(name = "differential_diagnosis", length = 160)
    private List<String> differentialDiagnoses = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "diagnosis_case_recommendations", joinColumns = @JoinColumn(name = "diagnosis_case_id"))
    @Column(name = "recommendation", length = 256)
    private List<String> recommendations = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DiagnosisStatus status = DiagnosisStatus.PENDING_REVIEW;

    @Column(name = "confirmed_disease", length = 160)
    private String confirmedDisease;

    @Column(length = 80)
    private String reviewer;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    protected DiagnosisCase() {
    }

    public DiagnosisCase(String caseNo, Patient patient, String chiefComplaint, List<String> symptoms,
                         Map<String, BigDecimal> indicators) {
        this.caseNo = caseNo;
        this.patient = patient;
        this.chiefComplaint = chiefComplaint;
        this.symptoms = new ArrayList<>(symptoms == null ? List.of() : symptoms);
        this.indicators = new LinkedHashMap<>(indicators == null ? Map.of() : indicators);
    }

    public void applyPrediction(String providerName, AiDiagnosisPrediction prediction) {
        this.aiProvider = providerName;
        this.modelVersion = prediction.modelVersion();
        this.predictedDisease = prediction.predictedDisease();
        this.riskLevel = prediction.riskLevel();
        this.confidenceScore = prediction.confidenceScore();
        this.department = prediction.department();
        this.differentialDiagnoses = new ArrayList<>(prediction.differentialDiagnoses());
        this.recommendations = new ArrayList<>(prediction.recommendations());
        this.status = DiagnosisStatus.PENDING_REVIEW;
    }

    public void review(String confirmedDisease, String reviewer) {
        this.confirmedDisease = confirmedDisease;
        this.reviewer = reviewer;
        this.reviewedAt = Instant.now();
        this.status = DiagnosisStatus.REVIEWED;
    }

    public boolean isAiHit() {
        return status == DiagnosisStatus.REVIEWED
                && confirmedDisease != null
                && predictedDisease != null
                && confirmedDisease.trim().equalsIgnoreCase(predictedDisease.trim());
    }

    public Long getId() {
        return id;
    }

    public String getCaseNo() {
        return caseNo;
    }

    public Patient getPatient() {
        return patient;
    }

    public String getChiefComplaint() {
        return chiefComplaint;
    }

    public List<String> getSymptoms() {
        return List.copyOf(symptoms);
    }

    public Map<String, BigDecimal> getIndicators() {
        return Map.copyOf(indicators);
    }

    public String getDepartment() {
        return department;
    }

    public String getPredictedDisease() {
        return predictedDisease;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }

    public String getAiProvider() {
        return aiProvider;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public List<String> getDifferentialDiagnoses() {
        return List.copyOf(differentialDiagnoses);
    }

    public List<String> getRecommendations() {
        return List.copyOf(recommendations);
    }

    public DiagnosisStatus getStatus() {
        return status;
    }

    public String getConfirmedDisease() {
        return confirmedDisease;
    }

    public String getReviewer() {
        return reviewer;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }
}
