package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.ReplaceDeveloperRequest;

import java.util.List;

public interface DeveloperService {

    List<DeveloperSummaryResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperSummaryResponse> getDevelopersBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request);

    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);
}
