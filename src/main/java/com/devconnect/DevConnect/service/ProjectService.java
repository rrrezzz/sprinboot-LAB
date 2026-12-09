package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.CreateProjectRequest;
import com.devconnect.DevConnect.dto.PatchProjectRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.dto.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.ReplaceProjectRequest;

import java.util.List;

public interface ProjectService {

    List<ProjectSummaryResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectSummaryResponse> getProjectsBySkill(String skill);

    List<ProjectSummaryResponse> getProjectsByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}
