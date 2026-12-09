package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.CreateProjectRequest;
import com.devconnect.DevConnect.dto.PatchProjectRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.dto.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.ReplaceProjectRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getAllProjects() {
        return toSummaryList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return buildProjectResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank.");
        }
        return toSummaryList(projectRepository.findProjectsBySkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return toSummaryList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        validateRequiredFields(request.getProjectTitle(), request.getProjectDescription(), request.getProjectOwnerId());

        String title = request.getProjectTitle().trim();
        Developer owner = resolveDeveloperOrThrow(request.getProjectOwnerId(), "Project owner");

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(title, owner.getId())) {
            throw new ConflictException(
                    "Project '" + title + "' already exists for owner id " + owner.getId() + ".");
        }

        List<Long> normalizedMemberIds = ProjectMapper.normalizeMemberIds(request.getMemberIds());
        List<Developer> members = resolveDevelopersOrThrow(normalizedMemberIds);

        Project saved = projectRepository.save(projectMapper.toEntity(request));
        return projectMapper.toResponse(saved, owner, members);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Project existing = findProjectOrThrow(projectId);
        validateRequiredFields(request.getProjectTitle(), request.getProjectDescription(), request.getProjectOwnerId());

        String title = request.getProjectTitle().trim();
        Developer owner = resolveDeveloperOrThrow(request.getProjectOwnerId(), "Project owner");

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(
                title, owner.getId(), projectId)) {
            throw new ConflictException(
                    "Another project '" + title + "' already exists for owner id " + owner.getId() + ".");
        }

        List<Long> normalizedMemberIds = ProjectMapper.normalizeMemberIds(request.getMemberIds());
        List<Developer> members = resolveDevelopersOrThrow(normalizedMemberIds);

        projectMapper.applyReplace(existing, request);
        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved, owner, members);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Project existing = findProjectOrThrow(projectId);

        if (request.isProjectTitleProvided()) {
            requireNonBlank(request.getProjectTitle(), "projectTitle");
        }
        if (request.isProjectDescriptionProvided()) {
            requireNonBlank(request.getProjectDescription(), "projectDescription");
        }
        if (request.isProjectOwnerIdProvided() && request.getProjectOwnerId() == null) {
            throw new BadRequestException("Field 'projectOwnerId' must not be null.");
        }

        String effectiveTitle = request.isProjectTitleProvided()
                ? request.getProjectTitle().trim()
                : existing.getProjectTitle();
        Long effectiveOwnerId = request.isProjectOwnerIdProvided()
                ? request.getProjectOwnerId()
                : existing.getProjectOwnerId();

        Developer owner = resolveDeveloperOrThrow(effectiveOwnerId, "Project owner");

        if ((request.isProjectTitleProvided() || request.isProjectOwnerIdProvided())
                && projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(
                        effectiveTitle, effectiveOwnerId, projectId)) {
            throw new ConflictException(
                    "Another project '" + effectiveTitle + "' already exists for owner id " + effectiveOwnerId + ".");
        }

        List<Long> effectiveMemberIds = request.isMemberIdsProvided()
                ? ProjectMapper.normalizeMemberIds(request.getMemberIds())
                : existing.getMemberIds();
        List<Developer> members = resolveDevelopersOrThrow(effectiveMemberIds);

        projectMapper.applyPatch(existing, request);
        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved, owner, members);
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private Developer resolveDeveloperOrThrow(Long developerId, String roleLabel) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        roleLabel + " developer not found with id: " + developerId));
    }

    private List<Developer> resolveDevelopersOrThrow(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }
        List<Developer> found = developerRepository.findAllById(memberIds);
        Map<Long, Developer> byId = new HashMap<>();
        for (Developer developer : found) {
            byId.put(developer.getId(), developer);
        }
        List<Developer> ordered = new ArrayList<>(memberIds.size());
        for (Long memberId : memberIds) {
            Developer member = byId.get(memberId);
            if (member == null) {
                throw new ResourceNotFoundException("Member developer not found with id: " + memberId);
            }
            ordered.add(member);
        }
        return ordered;
    }

    private ProjectResponse buildProjectResponse(Project project) {
        Developer owner = developerRepository.findById(project.getProjectOwnerId()).orElse(null);
        List<Long> memberIds = project.getMemberIds();
        List<Developer> members = List.of();
        if (memberIds != null && !memberIds.isEmpty()) {
            List<Developer> found = developerRepository.findAllById(memberIds);
            Map<Long, Developer> byId = new HashMap<>();
            for (Developer developer : found) {
                byId.put(developer.getId(), developer);
            }
            List<Developer> ordered = new ArrayList<>();
            for (Long memberId : memberIds) {
                Developer member = byId.get(memberId);
                if (member != null) {
                    ordered.add(member);
                }
            }
            members = ordered;
        }
        return projectMapper.toResponse(project, owner, members);
    }

    private void validateRequiredFields(String title, String description, Long ownerId) {
        requireNonBlank(title, "projectTitle");
        requireNonBlank(description, "projectDescription");
        if (ownerId == null) {
            throw new BadRequestException("Field 'projectOwnerId' must not be null.");
        }
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' must not be null or blank.");
        }
    }

    private List<ProjectSummaryResponse> toSummaryList(List<Project> projects) {
        List<ProjectSummaryResponse> responses = new ArrayList<>(projects.size());
        for (Project project : projects) {
            responses.add(projectMapper.toSummaryResponse(project));
        }
        return responses;
    }
}
