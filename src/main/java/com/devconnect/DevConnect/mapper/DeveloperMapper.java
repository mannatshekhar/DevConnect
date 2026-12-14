package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Converts between Developer entities and Developer DTOs.
 * Skills are NOT resolved here (that needs the SkillRepository), the service
 * resolves them and sets them on the entity.
 */
@Component
public class DeveloperMapper {

    /** New entity from a create request. id / createdAt / updatedAt are left to JPA. */
    public Developer toEntity(CreateDeveloperRequestDTO request) {
        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setEmail(normalizeEmail(request.getEmail()));
        developer.setPhoneNumber(request.getPhoneNumber().trim());
        developer.setBio(request.getBio().trim());
        developer.setCity(blankToNull(request.getCity()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(blankToNull(request.getGithubUrl()));
        developer.setLinkedInURL(blankToNull(request.getLinkedinUrl()));
        return developer;
    }

    /** PUT: every editable field is overwritten. id and createdAt are never touched. */
    public void applyFullUpdate(Developer developer, UpdateDeveloperRequestDTO request) {
        developer.setName(request.getName().trim());
        developer.setEmail(normalizeEmail(request.getEmail()));
        developer.setPhoneNumber(request.getPhoneNumber().trim());
        developer.setBio(request.getBio().trim());
        developer.setCity(blankToNull(request.getCity()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(blankToNull(request.getGithubUrl()));
        developer.setLinkedInURL(blankToNull(request.getLinkedinUrl()));
    }

    /** PATCH: only non-null fields are applied. "" clears the optional fields. */
    public void applyPatch(Developer developer, PatchDeveloperRequestDTO request) {
        if (request.getName() != null) {
            developer.setName(request.getName().trim());
        }
        if (request.getEmail() != null) {
            developer.setEmail(normalizeEmail(request.getEmail()));
        }
        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber().trim());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio().trim());
        }
        if (request.getCity() != null) {
            developer.setCity(blankToNull(request.getCity()));
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(blankToNull(request.getGithubUrl()));
        }
        if (request.getLinkedinUrl() != null) {
            developer.setLinkedInURL(blankToNull(request.getLinkedinUrl()));
        }
    }

    public DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedinUrl(developer.getLinkedInURL());
        response.setSkills(skillNames(developer.getSkills()));
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public List<DeveloperResponseDTO> toResponseList(List<Developer> developers) {
        return developers.stream().map(this::toResponse).toList();
    }

    public DeveloperSummaryDTO toSummary(Developer developer) {
        return new DeveloperSummaryDTO(developer.getDeveloperId(), developer.getName(), developer.getEmail());
    }

    // ─── helpers ──────────────────────────────────────────────────

    static List<String> skillNames(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream().map(Skill::getName).sorted().toList();
    }

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    /** Optional text fields: "" or "   " are stored as null. */
    static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
