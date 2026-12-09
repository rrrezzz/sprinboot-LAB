package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.CreateProjectRequest;
import com.devconnect.DevConnect.dto.PatchProjectRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.dto.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.ReplaceProjectRequest;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectById(projectId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectsBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectsBySkill(skill));
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectsByDeveloperId(@PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloperId(developerId));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@RequestBody CreateProjectRequest request) {
        ProjectResponse created = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(@PathVariable Long projectId,
                                                          @RequestBody ReplaceProjectRequest request) {
        return ResponseEntity.ok(projectService.replaceProject(projectId, request));
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long projectId,
                                                         @RequestBody PatchProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(projectId, request));
    }
}
