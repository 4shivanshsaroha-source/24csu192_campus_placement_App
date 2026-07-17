package com.careerconnect.controller;

import com.careerconnect.dto.request.CreateCompanyRequest;
import com.careerconnect.dto.response.CompanyResponse;
import com.careerconnect.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    /**
     * POST /api/companies  → 201
     */
    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(
            @Valid @RequestBody CreateCompanyRequest request) {
        var company = companyService.createCompany(
                request.getName(), request.getSector(), request.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(CompanyResponse.from(company));
    }

    /**
     * GET /api/companies/{companyId}  → 200 / 404
     */
    @GetMapping("/{companyId}")
    public ResponseEntity<CompanyResponse> getCompany(@PathVariable String companyId) {
        return ResponseEntity.ok(CompanyResponse.from(companyService.getCompany(companyId)));
    }
}
