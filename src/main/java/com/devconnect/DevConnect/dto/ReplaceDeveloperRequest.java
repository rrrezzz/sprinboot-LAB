package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Request DTO for full replacement of an existing Developer (PUT /api/v1/developers/{id}).
 * All mutable fields are replaced with the submitted values; optional fields sent as null
 * clear existing values. Server-controlled fields (id, createdAt, updatedAt) are excluded.
 */
public class ReplaceDeveloperRequest {

    private String name;
    private String phoneNumber;
    private String email;
    private String bio;
    private String city;
    private List<String> skills;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;

    public ReplaceDeveloperRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public void setGithubInURL(String githubInURL) {
        this.githubInURL = githubInURL;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }
}
