package com.careerconnect.service;

import com.careerconnect.domain.entity.Company;
import com.careerconnect.exception.ResourceNotFoundException;
import com.careerconnect.repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public Company createCompany(String name, String sector, String description) {
        Company company = new Company(name, sector, description);
        return companyRepository.save(company);
    }

    public Company getCompany(String id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", id));
    }

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }
}
