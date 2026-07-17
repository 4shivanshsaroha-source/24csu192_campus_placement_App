package com.careerconnect.dto.response;

import com.careerconnect.domain.entity.Company;

public class CompanyResponse {
    private String id;
    private String name;
    private String sector;
    private String description;

    public static CompanyResponse from(Company company) {
        CompanyResponse r = new CompanyResponse();
        r.id = company.getId();
        r.name = company.getName();
        r.sector = company.getSector();
        r.description = company.getDescription();
        return r;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSector() { return sector; }
    public String getDescription() { return description; }
}
