package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.DeveloperService;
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

@WebMvcTest(DeveloperController.class)
class DeveloperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    @Test
    void createDeveloper_returns201AndDto() throws Exception {
        DeveloperResponse response = sampleResponse(1L);
        when(developerService.createDeveloper(any(CreateDeveloperRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada Lovelace",
                                  "phoneNumber": "9998887776",
                                  "email": "ada@devconnect.io",
                                  "bio": "Backend engineer",
                                  "city": "Bengaluru",
                                  "skills": ["Java", "Spring Boot"],
                                  "linkedInURL": "https://linkedin.com/in/ada",
                                  "githubInURL": "https://github.com/ada",
                                  "yearsOfExperience": 4.5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@devconnect.io"))
                .andExpect(jsonPath("$.skills[0]").value("Java"));
    }

    @Test
    void createDeveloper_duplicateReturns409() throws Exception {
        when(developerService.createDeveloper(any(CreateDeveloperRequest.class)))
                .thenThrow(new ConflictException("Duplicate email"));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada",
                                  "phoneNumber": "9998887776",
                                  "email": "ada@devconnect.io",
                                  "bio": "Backend engineer"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllDevelopers_returnsSummaryList() throws Exception {
        DeveloperSummaryResponse summary = new DeveloperSummaryResponse();
        summary.setId(1L);
        summary.setName("Ada Lovelace");
        summary.setEmail("ada@devconnect.io");
        summary.setSkills(List.of("Java"));
        when(developerService.getAllDevelopers()).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Ada Lovelace"))
                .andExpect(jsonPath("$[0].phoneNumber").doesNotExist());
    }

    @Test
    void getDeveloperById_unknownIdReturns404() throws Exception {
        when(developerService.getDeveloperById(999L))
                .thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchDevelopersBySkill_returnsMatches() throws Exception {
        when(developerService.getDevelopersBySkill("Java")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void replaceDeveloper_putReturns200() throws Exception {
        when(developerService.replaceDeveloper(eq(1L), any(ReplaceDeveloperRequest.class)))
                .thenReturn(sampleResponse(1L));

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada Lovelace",
                                  "phoneNumber": "9998887776",
                                  "email": "ada@devconnect.io",
                                  "bio": "Updated bio",
                                  "skills": ["Java", "PostgreSQL"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void patchDeveloper_tracksProvidedVsOmittedFields() throws Exception {
        when(developerService.updateDeveloper(eq(1L), any(PatchDeveloperRequest.class)))
                .thenReturn(sampleResponse(1L));

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "Patched bio",
                                  "city": null
                                }
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchDeveloperRequest> captor = ArgumentCaptor.forClass(PatchDeveloperRequest.class);
        verify(developerService).updateDeveloper(eq(1L), captor.capture());
        PatchDeveloperRequest captured = captor.getValue();
        assertThat(captured.isBioProvided()).isTrue();
        assertThat(captured.getBio()).isEqualTo("Patched bio");
        assertThat(captured.isCityProvided()).isTrue();
        assertThat(captured.getCity()).isNull();
        assertThat(captured.isNameProvided()).isFalse();
        assertThat(captured.isEmailProvided()).isFalse();
    }

    private DeveloperResponse sampleResponse(Long id) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(id);
        response.setName("Ada Lovelace");
        response.setPhoneNumber("9998887776");
        response.setEmail("ada@devconnect.io");
        response.setBio("Backend engineer");
        response.setCity("Bengaluru");
        response.setSkills(List.of("Java", "Spring Boot"));
        response.setCreatedAt(LocalDateTime.now());
        return response;
    }
}
