package com.careerconnect.domain.entity;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a recruiting company.
 */
public class Company {

    private final String id;
    private String name;
    private String sector;
    private String description;

    public Company(String name, String sector, String description) {
        validateName(name);
        validateSector(sector);

        this.id = UUID.randomUUID().toString();
        this.name = name.trim();
        this.sector = sector.trim();
        this.description = description == null ? "" : description.trim();
    }

    // ---- Controlled update ----

    public void updateDetails(String name, String sector, String description) {
        validateName(name);
        validateSector(sector);
        this.name = name.trim();
        this.sector = sector.trim();
        this.description = description == null ? "" : description.trim();
    }

    // ---- Validation ----

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Company name must not be blank");
        }
    }

    private static void validateSector(String sector) {
        if (sector == null || sector.isBlank()) {
            throw new IllegalArgumentException("Company sector must not be blank");
        }
    }

    // ---- Getters ----

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSector() { return sector; }
    public String getDescription() { return description; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Company)) return false;
        return Objects.equals(id, ((Company) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Company{id='" + id + "', name='" + name + "', sector='" + sector + "'}";
    }
}
