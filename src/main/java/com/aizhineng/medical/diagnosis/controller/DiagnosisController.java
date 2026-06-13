package com.aizhineng.medical.diagnosis.controller;

import com.aizhineng.medical.common.PageResponse;
import com.aizhineng.medical.diagnosis.dto.DiagnosisResponse;
import com.aizhineng.medical.diagnosis.dto.ReviewDiagnosisRequest;
import com.aizhineng.medical.diagnosis.dto.SubmitDiagnosisRequest;
import com.aizhineng.medical.diagnosis.service.DiagnosisService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/diagnoses")
public class DiagnosisController {
    private final DiagnosisService diagnosisService;

    public DiagnosisController(DiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DiagnosisResponse submit(@Valid @RequestBody SubmitDiagnosisRequest request) {
        return diagnosisService.submit(request);
    }

    @GetMapping("/{id}")
    public DiagnosisResponse get(@PathVariable Long id) {
        return diagnosisService.get(id);
    }

    @GetMapping
    public PageResponse<DiagnosisResponse> list(
            @RequestParam(required = false) Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(diagnosisService.list(patientId, pageable));
    }

    @PostMapping("/{id}/review")
    public DiagnosisResponse review(@PathVariable Long id, @Valid @RequestBody ReviewDiagnosisRequest request) {
        return diagnosisService.review(id, request);
    }
}
