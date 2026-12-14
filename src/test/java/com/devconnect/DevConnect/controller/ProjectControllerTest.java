package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.CreateProjectRequest;
import com.devconnect.DevConnect.dto.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.PatchProjectRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.dto.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.ReplaceProjectRequest;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void createProject_returns201WithBoundedOwnerSummary() throws Exception {
        when(projectService.createProject(any(CreateProjectRequest.class)))
                .thenReturn(sampleResponse(10L));

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect API",
                                  "projectDescription": "Developer collaboration platform",
                                  "skills": ["Java", "Spring Boot"],
                                  "projectOwnerId": 1,
                                  "memberIds": [1, 2],
                                  "gitHubUrl": "https://github.com/org/devconnect"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(10))
                .andExpect(jsonPath("$.projectTitle").value("DevConnect API"))
                .andExpect(jsonPath("$.owner.id").value(1))
                .andExpect(jsonPath("$.owner.name").value("Ada Lovelace"));
    }

    @Test
    void getProjectById_unknownReturns404() throws Exception {
        when(projectService.getProjectById(404L))
                .thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(get("/api/v1/projects/404"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProjectsByDeveloperId_returnsList() throws Exception {
        ProjectSummaryResponse summary = new ProjectSummaryResponse();
        summary.setProjectId(10L);
        summary.setProjectTitle("DevConnect API");
        summary.setProjectOwnerId(1L);
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));
    }

    @Test
    void replaceProject_putReturns200() throws Exception {
        when(projectService.replaceProject(eq(10L), any(ReplaceProjectRequest.class)))
                .thenReturn(sampleResponse(10L));

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect API v2",
                                  "projectDescription": "Updated description",
                                  "skills": ["Java"],
                                  "projectOwnerId": 1,
                                  "memberIds": [1]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));
    }

    @Test
    void patchProject_tracksProvidedFields() throws Exception {
        when(projectService.updateProject(eq(10L), any(PatchProjectRequest.class)))
                .thenReturn(sampleResponse(10L));

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Renamed Project",
                                  "gitHubUrl": null
                                }
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchProjectRequest> captor = ArgumentCaptor.forClass(PatchProjectRequest.class);
        verify(projectService).updateProject(eq(10L), captor.capture());
        PatchProjectRequest captured = captor.getValue();
        assertThat(captured.isProjectTitleProvided()).isTrue();
        assertThat(captured.isGitHubUrlProvided()).isTrue();
        assertThat(captured.getGitHubUrl()).isNull();
        assertThat(captured.isProjectDescriptionProvided()).isFalse();
    }

    private ProjectResponse sampleResponse(Long projectId) {
        DeveloperSummaryResponse owner = new DeveloperSummaryResponse();
        owner.setId(1L);
        owner.setName("Ada Lovelace");
        owner.setEmail("ada@devconnect.io");

        ProjectResponse response = new ProjectResponse();
        response.setProjectId(projectId);
        response.setProjectTitle("DevConnect API");
        response.setProjectDescription("Developer collaboration platform");
        response.setSkills(List.of("Java", "Spring Boot"));
        response.setProjectOwnerId(1L);
        response.setOwner(owner);
        response.setMemberIds(List.of(1L, 2L));
        response.setMembers(List.of(owner));
        response.setProjectCreatedAt(LocalDateTime.now());
        return response;
    }
}
