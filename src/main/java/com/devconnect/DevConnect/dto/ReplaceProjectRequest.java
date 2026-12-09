package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Request DTO for full replacement of an existing Project (PUT /api/v1/projects/{projectId}).
 * All mutable fields are overwritten; optional fields sent as null clear existing values.
 * Server-controlled fields (projectId, projectCreatedAt) are preserved.
 */
public class ReplaceProjectRequest {

    private String projectTitle;
    private String projectDescription;
    private List<String> skills;
    private Long projectOwnerId;
    private String gitHubUrl;
    private List<Long> memberIds;

    public ReplaceProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public Long getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}
