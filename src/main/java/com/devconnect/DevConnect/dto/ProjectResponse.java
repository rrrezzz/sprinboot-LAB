package com.devconnect.DevConnect.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Full single-object response DTO for Project endpoints.
 * Related Developers (owner and members) are represented using IDs and
 * bounded summary DTOs rather than nested persistence entities.
 */
public class ProjectResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private List<String> skills;
    private Long projectOwnerId;
    private DeveloperSummaryResponse owner;
    private List<Long> memberIds;
    private List<DeveloperSummaryResponse> members;
    private String gitHubUrl;
    private LocalDateTime projectCreatedAt;

    public ProjectResponse() {}

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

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

    public DeveloperSummaryResponse getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryResponse owner) {
        this.owner = owner;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    public List<DeveloperSummaryResponse> getMembers() {
        return members;
    }

    public void setMembers(List<DeveloperSummaryResponse> members) {
        this.members = members;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }
}
