package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Request DTO for partial update of a Project (PATCH /api/v1/projects/{projectId}).
 * <p>
 * Omitted JSON fields leave the corresponding entity field unchanged.
 * Explicit null values clear nullable fields (gitHubUrl -> null, skills -> [],
 * memberIds -> []), while explicit nulls on required non-nullable fields
 * (projectTitle, projectDescription, projectOwnerId) are rejected with HTTP 400.
 */
public class PatchProjectRequest {

    private String projectTitle;
    private boolean projectTitleProvided;

    private String projectDescription;
    private boolean projectDescriptionProvided;

    private List<String> skills;
    private boolean skillsProvided;

    private Long projectOwnerId;
    private boolean projectOwnerIdProvided;

    private String gitHubUrl;
    private boolean gitHubUrlProvided;

    private List<Long> memberIds;
    private boolean memberIdsProvided;

    public PatchProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public boolean isProjectTitleProvided() {
        return projectTitleProvided;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
        this.projectDescriptionProvided = true;
    }

    public boolean isProjectDescriptionProvided() {
        return projectDescriptionProvided;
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

    public Long getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
        this.projectOwnerIdProvided = true;
    }

    public boolean isProjectOwnerIdProvided() {
        return projectOwnerIdProvided;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlProvided = true;
    }

    public boolean isGitHubUrlProvided() {
        return gitHubUrlProvided;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
        this.memberIdsProvided = true;
    }

    public boolean isMemberIdsProvided() {
        return memberIdsProvided;
    }
}
