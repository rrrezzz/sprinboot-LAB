package com.devconnect.DevConnect.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long projectId;

    @Column(name = "project_title",
            nullable = false)
    private String projectTitle;

    @Column(name = "project_description",
            nullable = false)
    private String projectDescription;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "project_skills",
            joinColumns = @JoinColumn(name = "projectId"))
    private List<String> skills = new ArrayList<>();

    @Column(name = "project_owner_id",
            nullable = false)
    private Long projectOwnerId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime projectCreatedAt;

    @Column(name = "github_url")
    private String gitHubUrl;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "project_members",
            joinColumns = @JoinColumn(name = "project_id"))
    private List<Long> memberIds = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.projectCreatedAt = LocalDateTime.now();
    }

    public Project() {}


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
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        this.skills.clear();
        if (skills != null) {
            this.skills.addAll(skills);
        }
    }

    public Long getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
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
        if (this.memberIds == null) {
            this.memberIds = new ArrayList<>();
        }
        this.memberIds.clear();
        if (memberIds != null) {
            this.memberIds.addAll(memberIds);
        }
    }
}
