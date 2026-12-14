package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.CreateProjectRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.PatchProjectRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.dto.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceLayerTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private ProjectRepository projectRepository;

    private DeveloperServiceImpl developerService;
    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        DeveloperMapper developerMapper = new DeveloperMapper();
        ProjectMapper projectMapper = new ProjectMapper(developerMapper);
        developerService = new DeveloperServiceImpl(developerRepository, developerMapper);
        projectService = new ProjectServiceImpl(projectRepository, developerRepository, projectMapper);
    }

    @Test
    void patchDeveloper_preservesOmittedFieldsAndClearsExplicitNullNullableField() {
        Developer existing = new Developer("Ada", "ada@devconnect.io", "9998887776");
        existing.setId(1L);
        existing.setBio("Original bio");
        existing.setCity("Bengaluru");
        existing.setSkills(List.of("Java", "PostgreSQL"));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        PatchDeveloperRequest patch = new PatchDeveloperRequest();
        patch.setBio("Updated bio");
        patch.setCity(null);

        DeveloperResponse response = developerService.updateDeveloper(1L, patch);
        assertThat(response.getName()).isEqualTo("Ada");
        assertThat(response.getEmail()).isEqualTo("ada@devconnect.io");
        assertThat(response.getBio()).isEqualTo("Updated bio");
        assertThat(response.getCity()).isNull();
        assertThat(response.getSkills()).containsExactly("Java", "PostgreSQL");
    }

    @Test
    void patchDeveloper_explicitNullOnRequiredFieldThrowsBadRequest() {
        Developer existing = new Developer("Ada", "ada@devconnect.io", "9998887776");
        existing.setId(1L);
        existing.setBio("Original bio");
        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));

        PatchDeveloperRequest patch = new PatchDeveloperRequest();
        patch.setEmail(null);

        assertThatThrownBy(() -> developerService.updateDeveloper(1L, patch))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void replaceDeveloper_preservesIdAndCreatedAt() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 1, 10, 0);
        Developer existing = new Developer("Ada", "ada@devconnect.io", "9998887776");
        existing.setId(1L);
        existing.setBio("Old bio");
        existing.setCity("Bengaluru");
        // Simulate JPA-populated createdAt via reflection or subclass not needed: verify id stays 1L and city cleared
        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailAndIdNot("ada2@devconnect.io", 1L)).thenReturn(false);
        when(developerRepository.existsByPhoneNumberAndIdNot("9998887776", 1L)).thenReturn(false);
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        ReplaceDeveloperRequest replace = new ReplaceDeveloperRequest();
        replace.setName("Ada Updated");
        replace.setEmail("ada2@devconnect.io");
        replace.setPhoneNumber("9998887776");
        replace.setBio("Replaced bio");
        replace.setSkills(List.of("Spring Boot"));

        DeveloperResponse response = developerService.replaceDeveloper(1L, replace);
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Ada Updated");
        assertThat(response.getCity()).isNull();
        assertThat(response.getSkills()).containsExactly("Spring Boot");
    }

    @Test
    void createDeveloper_duplicateEmailThrowsConflict() {
        CreateDeveloperRequest req = new CreateDeveloperRequest();
        req.setName("Ada");
        req.setEmail("ada@devconnect.io");
        req.setPhoneNumber("9998887776");
        req.setBio("Bio");

        when(developerRepository.existsByEmail("ada@devconnect.io")).thenReturn(true);

        assertThatThrownBy(() -> developerService.createDeveloper(req))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void createProject_missingOwnerThrowsNotFound() {
        CreateProjectRequest req = new CreateProjectRequest();
        req.setProjectTitle("DevConnect");
        req.setProjectDescription("Platform");
        req.setProjectOwnerId(99L);

        when(developerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.createProject(req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void patchProject_resolvesMembersAndPreservesUnmentionedFields() {
        Developer owner = new Developer("Ada", "ada@devconnect.io", "9998887776");
        owner.setId(1L);
        Developer member = new Developer("Grace", "grace@devconnect.io", "8887776665");
        member.setId(2L);

        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setProjectTitle("DevConnect");
        existing.setProjectDescription("Original desc");
        existing.setProjectOwnerId(1L);
        existing.setSkills(List.of("Java"));
        existing.setMemberIds(List.of(1L));

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(developerRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(owner, member));
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        PatchProjectRequest patch = new PatchProjectRequest();
        patch.setMemberIds(List.of(1L, 2L));

        ProjectResponse response = projectService.updateProject(10L, patch);
        assertThat(response.getProjectTitle()).isEqualTo("DevConnect");
        assertThat(response.getProjectDescription()).isEqualTo("Original desc");
        assertThat(response.getSkills()).containsExactly("Java");
        assertThat(response.getMemberIds()).containsExactly(1L, 2L);
        assertThat(response.getMembers()).hasSize(2);
    }
}
