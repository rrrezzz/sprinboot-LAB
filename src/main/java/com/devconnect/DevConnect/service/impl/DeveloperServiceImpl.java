package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getAllDevelopers() {
        List<Developer> developers = developerRepository.findAll();
        return toSummaryList(developers);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = findDeveloperOrThrow(id);
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank.");
        }
        List<Developer> developers = developerRepository.getDeveloperBySkill(skill.trim());
        return toSummaryList(developers);
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        validateRequiredFields(request.getName(), request.getPhoneNumber(), request.getEmail(), request.getBio());

        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();

        if (developerRepository.existsByEmail(email)) {
            throw new ConflictException("A developer with email '" + email + "' already exists.");
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ConflictException("A developer with phone number '" + phoneNumber + "' already exists.");
        }

        Developer saved = developerRepository.save(developerMapper.toEntity(request));
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Developer existing = findDeveloperOrThrow(id);
        validateRequiredFields(request.getName(), request.getPhoneNumber(), request.getEmail(), request.getBio());

        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();

        if (developerRepository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictException("Another developer with email '" + email + "' already exists.");
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new ConflictException("Another developer with phone number '" + phoneNumber + "' already exists.");
        }

        developerMapper.applyReplace(existing, request);
        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Developer existing = findDeveloperOrThrow(id);

        if (request.isNameProvided()) {
            requireNonBlank(request.getName(), "name");
        }
        if (request.isPhoneNumberProvided()) {
            requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            String phoneNumber = request.getPhoneNumber().trim();
            if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
                throw new ConflictException("Another developer with phone number '" + phoneNumber + "' already exists.");
            }
        }
        if (request.isEmailProvided()) {
            requireNonBlank(request.getEmail(), "email");
            String email = request.getEmail().trim();
            if (developerRepository.existsByEmailAndIdNot(email, id)) {
                throw new ConflictException("Another developer with email '" + email + "' already exists.");
            }
        }
        if (request.isBioProvided()) {
            requireNonBlank(request.getBio(), "bio");
        }

        developerMapper.applyPatch(existing, request);
        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
    }

    private void validateRequiredFields(String name, String phoneNumber, String email, String bio) {
        requireNonBlank(name, "name");
        requireNonBlank(phoneNumber, "phoneNumber");
        requireNonBlank(email, "email");
        requireNonBlank(bio, "bio");
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' must not be null or blank.");
        }
    }

    private List<DeveloperSummaryResponse> toSummaryList(List<Developer> developers) {
        List<DeveloperSummaryResponse> responses = new ArrayList<>(developers.size());
        for (Developer developer : developers) {
            responses.add(developerMapper.toSummaryResponse(developer));
        }
        return responses;
    }
}
