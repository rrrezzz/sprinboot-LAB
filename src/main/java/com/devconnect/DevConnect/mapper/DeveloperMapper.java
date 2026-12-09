package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Maps between Developer entities and Developer request/response DTOs.
 */
@Component
public class DeveloperMapper {

    public Developer toEntity(CreateDeveloperRequest request) {
        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setPhoneNumber(request.getPhoneNumber().trim());
        developer.setEmail(request.getEmail().trim());
        developer.setBio(request.getBio().trim());
        developer.setCity(trimOrNull(request.getCity()));
        developer.setSkills(normalizeSkills(request.getSkills()));
        developer.setLinkedInURL(trimOrNull(request.getLinkedInURL()));
        developer.setGithubInURL(trimOrNull(request.getGithubInURL()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        return developer;
    }

    public void applyReplace(Developer target, ReplaceDeveloperRequest request) {
        target.setName(request.getName().trim());
        target.setPhoneNumber(request.getPhoneNumber().trim());
        target.setEmail(request.getEmail().trim());
        target.setBio(request.getBio().trim());
        target.setCity(trimOrNull(request.getCity()));
        target.setSkills(normalizeSkills(request.getSkills()));
        target.setLinkedInURL(trimOrNull(request.getLinkedInURL()));
        target.setGithubInURL(trimOrNull(request.getGithubInURL()));
        target.setYearsOfExperience(request.getYearsOfExperience());
    }

    public void applyPatch(Developer target, PatchDeveloperRequest request) {
        if (request.isNameProvided()) {
            target.setName(request.getName().trim());
        }
        if (request.isPhoneNumberProvided()) {
            target.setPhoneNumber(request.getPhoneNumber().trim());
        }
        if (request.isEmailProvided()) {
            target.setEmail(request.getEmail().trim());
        }
        if (request.isBioProvided()) {
            target.setBio(request.getBio().trim());
        }
        if (request.isCityProvided()) {
            target.setCity(trimOrNull(request.getCity()));
        }
        if (request.isSkillsProvided()) {
            target.setSkills(normalizeSkills(request.getSkills()));
        }
        if (request.isLinkedInURLProvided()) {
            target.setLinkedInURL(trimOrNull(request.getLinkedInURL()));
        }
        if (request.isGithubInURLProvided()) {
            target.setGithubInURL(trimOrNull(request.getGithubInURL()));
        }
        if (request.isYearsOfExperienceProvided()) {
            target.setYearsOfExperience(request.getYearsOfExperience());
        }
    }

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkills(copyList(developer.getSkills()));
        response.setLinkedInURL(developer.getLinkedInURL());
        response.setGithubInURL(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public DeveloperSummaryResponse toSummaryResponse(Developer developer) {
        DeveloperSummaryResponse summary = new DeveloperSummaryResponse();
        summary.setId(developer.getId());
        summary.setName(developer.getName());
        summary.setEmail(developer.getEmail());
        summary.setCity(developer.getCity());
        summary.setSkills(copyList(developer.getSkills()));
        summary.setGithubInURL(developer.getGithubInURL());
        summary.setYearsOfExperience(developer.getYearsOfExperience());
        return summary;
    }

    public static List<String> normalizeSkills(List<String> skills) {
        if (skills == null) {
            return new ArrayList<>();
        }
        Set<String> cleaned = new LinkedHashSet<>();
        for (String skill : skills) {
            if (skill != null && !skill.isBlank()) {
                cleaned.add(skill.trim());
            }
        }
        return new ArrayList<>(cleaned);
    }

    public static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static <T> List<T> copyList(List<T> source) {
        if (source == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(source);
    }
}
