package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.CreateProjectRequest;
import com.devconnect.DevConnect.dto.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.PatchProjectRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.dto.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.ReplaceProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Maps between Project entities and Project request/response DTOs.
 */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public Project toEntity(CreateProjectRequest request) {
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle().trim());
        project.setProjectDescription(request.getProjectDescription().trim());
        project.setSkills(DeveloperMapper.normalizeSkills(request.getSkills()));
        project.setProjectOwnerId(request.getProjectOwnerId());
        project.setGitHubUrl(DeveloperMapper.trimOrNull(request.getGitHubUrl()));
        project.setMemberIds(normalizeMemberIds(request.getMemberIds()));
        return project;
    }

    public void applyReplace(Project target, ReplaceProjectRequest request) {
        target.setProjectTitle(request.getProjectTitle().trim());
        target.setProjectDescription(request.getProjectDescription().trim());
        target.setSkills(DeveloperMapper.normalizeSkills(request.getSkills()));
        target.setProjectOwnerId(request.getProjectOwnerId());
        target.setGitHubUrl(DeveloperMapper.trimOrNull(request.getGitHubUrl()));
        target.setMemberIds(normalizeMemberIds(request.getMemberIds()));
    }

    public void applyPatch(Project target, PatchProjectRequest request) {
        if (request.isProjectTitleProvided()) {
            target.setProjectTitle(request.getProjectTitle().trim());
        }
        if (request.isProjectDescriptionProvided()) {
            target.setProjectDescription(request.getProjectDescription().trim());
        }
        if (request.isSkillsProvided()) {
            target.setSkills(DeveloperMapper.normalizeSkills(request.getSkills()));
        }
        if (request.isProjectOwnerIdProvided()) {
            target.setProjectOwnerId(request.getProjectOwnerId());
        }
        if (request.isGitHubUrlProvided()) {
            target.setGitHubUrl(DeveloperMapper.trimOrNull(request.getGitHubUrl()));
        }
        if (request.isMemberIdsProvided()) {
            target.setMemberIds(normalizeMemberIds(request.getMemberIds()));
        }
    }

    public ProjectResponse toResponse(Project project, Developer owner, List<Developer> members) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setSkills(copyList(project.getSkills()));
        response.setProjectOwnerId(project.getProjectOwnerId());
        response.setOwner(owner != null ? developerMapper.toSummaryResponse(owner) : null);
        response.setMemberIds(copyList(project.getMemberIds()));

        List<DeveloperSummaryResponse> memberSummaries = new ArrayList<>();
        if (members != null) {
            for (Developer member : members) {
                memberSummaries.add(developerMapper.toSummaryResponse(member));
            }
        }
        response.setMembers(memberSummaries);
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    public ProjectSummaryResponse toSummaryResponse(Project project) {
        ProjectSummaryResponse summary = new ProjectSummaryResponse();
        summary.setProjectId(project.getProjectId());
        summary.setProjectTitle(project.getProjectTitle());
        summary.setProjectDescription(project.getProjectDescription());
        summary.setSkills(copyList(project.getSkills()));
        summary.setProjectOwnerId(project.getProjectOwnerId());
        summary.setMemberIds(copyList(project.getMemberIds()));
        summary.setGitHubUrl(project.getGitHubUrl());
        summary.setProjectCreatedAt(project.getProjectCreatedAt());
        return summary;
    }

    public static List<Long> normalizeMemberIds(List<Long> memberIds) {
        if (memberIds == null) {
            return new ArrayList<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long memberId : memberIds) {
            if (memberId != null) {
                uniqueIds.add(memberId);
            }
        }
        return new ArrayList<>(uniqueIds);
    }

    private static <T> List<T> copyList(List<T> source) {
        if (source == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(source);
    }
}
