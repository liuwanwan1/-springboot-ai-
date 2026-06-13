package com.aizhineng.medical.diagnosis.model;

import com.aizhineng.medical.common.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(
        name = "patients",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_patients_patient_no", columnNames = "patient_no"),
                @UniqueConstraint(name = "uk_patients_identity_no", columnNames = "identity_no")
        })
public class Patient extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_no", nullable = false, length = 48)
    private String patientNo;

    @Column(nullable = false, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Gender gender = Gender.UNKNOWN;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(length = 32)
    private String phone;

    @Column(name = "identity_no", length = 64)
    private String identityNo;

    @Column(length = 128)
    private String allergies;

    @Column(name = "chronic_diseases", length = 256)
    private String chronicDiseases;

    protected Patient() {
    }

    public Patient(String patientNo, String name, Gender gender, LocalDate birthDate, String phone,
                   String identityNo, String allergies, String chronicDiseases) {
        this.patientNo = patientNo;
        this.name = name;
        this.gender = gender == null ? Gender.UNKNOWN : gender;
        this.birthDate = birthDate;
        this.phone = phone;
        this.identityNo = identityNo;
        this.allergies = allergies;
        this.chronicDiseases = chronicDiseases;
    }

    public Long getId() {
        return id;
    }

    public String getPatientNo() {
        return patientNo;
    }

    public String getName() {
        return name;
    }

    public Gender getGender() {
        return gender;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public String getIdentityNo() {
        return identityNo;
    }

    public String getAllergies() {
        return allergies;
    }

    public String getChronicDiseases() {
        return chronicDiseases;
    }
}
