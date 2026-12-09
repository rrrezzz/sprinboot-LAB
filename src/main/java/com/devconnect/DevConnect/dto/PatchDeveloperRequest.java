package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Request DTO for partial update of a Developer (PATCH /api/v1/developers/{id}).
 * <p>
 * Omitted JSON fields leave the corresponding entity field unchanged.
 * Explicit null values clear nullable fields (city, linkedInURL, githubInURL,
 * yearsOfExperience, and skills -> empty list), while explicit nulls on required
 * non-nullable fields (name, phoneNumber, email, bio) are rejected with HTTP 400.
 */
public class PatchDeveloperRequest {

    private String name;
    private boolean nameProvided;

    private String phoneNumber;
    private boolean phoneNumberProvided;

    private String email;
    private boolean emailProvided;

    private String bio;
    private boolean bioProvided;

    private String city;
    private boolean cityProvided;

    private List<String> skills;
    private boolean skillsProvided;

    private String linkedInURL;
    private boolean linkedInURLProvided;

    private String githubInURL;
    private boolean githubInURLProvided;

    private Double yearsOfExperience;
    private boolean yearsOfExperienceProvided;

    public PatchDeveloperRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityProvided = true;
    }

    public boolean isCityProvided() {
        return cityProvided;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    public boolean isSkillsProvided() {
        return skillsProvided;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
        this.linkedInURLProvided = true;
    }

    public boolean isLinkedInURLProvided() {
        return linkedInURLProvided;
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public void setGithubInURL(String githubInURL) {
        this.githubInURL = githubInURL;
        this.githubInURLProvided = true;
    }

    public boolean isGithubInURLProvided() {
        return githubInURLProvided;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }
}
