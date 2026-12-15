package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.DeveloperCreateRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPatchRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPutRequestDto;
import com.devconnect.DevConnect.dto.DeveloperResponseDto;
import com.devconnect.DevConnect.dto.SkillRequestDto;
import jakarta.persistence.EntityNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private static final String DEFAULT_SKILL_CATEGORY = "General";

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDto> getAllDevelopers() {
        return developerMapper.toResponseDtoList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDto getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return developerMapper.toResponseDto(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDto> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill query parameter must not be blank");
        }
        List<Developer> developersWithSkill = developerRepository.findDevelopersBySkill(skill.trim());
        return developerMapper.toResponseDtoList(developersWithSkill);
    }

    @Override
    @Transactional
    public DeveloperResponseDto createDeveloper(DeveloperCreateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Developer request body must not be null");
        }

        validateRequiredFields(
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getYearsOfExperience()
        );

        validateUniqueness(
                request.getEmail().trim(),
                request.getPhoneNumber().trim(),
                trimToNull(request.getLinkedInURL()),
                trimToNull(request.getGithubInURL()),
                null
        );

        List<Skill> resolvedSkills = resolveSkills(request.getSkills());
        Developer developer = developerMapper.toNewEntity(request, resolvedSkills);
        Developer savedDeveloper = developerRepository.save(developer);
        return developerMapper.toResponseDto(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDto replaceDeveloper(Long developerId, DeveloperPutRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Developer request body must not be null");
        }

        Developer existing = findDeveloperOrThrow(developerId);

        validateRequiredFields(
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getYearsOfExperience()
        );

        validateUniqueness(
                request.getEmail().trim(),
                request.getPhoneNumber().trim(),
                trimToNull(request.getLinkedInURL()),
                trimToNull(request.getGithubInURL()),
                developerId
        );

        List<Skill> resolvedSkills = resolveSkills(request.getSkills());
        developerMapper.applyPut(existing, request, resolvedSkills);
        Developer savedDeveloper = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponseDto(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDto updateDeveloper(Long developerId, DeveloperPatchRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Developer request body must not be null");
        }

        Developer existing = findDeveloperOrThrow(developerId);

        if (request.getName() != null) {
            requireNonBlank(request.getName(), "name");
        }
        if (request.getEmail() != null) {
            requireNonBlank(request.getEmail(), "email");
        }
        if (request.getPhoneNumber() != null) {
            requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        }
        if (request.getBio() != null) {
            requireNonBlank(request.getBio(), "bio");
        }
        validateYearsOfExperience(request.getYearsOfExperience());

        validateUniqueness(
                request.getEmail() != null ? request.getEmail().trim() : null,
                request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null,
                trimToNull(request.getLinkedInURL()),
                trimToNull(request.getGithubInURL()),
                developerId
        );

        List<Skill> resolvedSkillsOrNull = request.getSkills() != null
                ? resolveSkills(request.getSkills())
                : null;

        developerMapper.applyPatch(existing, request, resolvedSkillsOrNull);
        Developer savedDeveloper = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponseDto(savedDeveloper);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        if (developerId == null) {
            throw new IllegalArgumentException("Developer id must not be null");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new EntityNotFoundException("Developer not found with id: " + developerId));
    }

    private void validateRequiredFields(
            String name,
            String email,
            String phoneNumber,
            String bio,
            Double yearsOfExperience) {
        requireNonBlank(name, "name");
        requireNonBlank(email, "email");
        requireNonBlank(phoneNumber, "phoneNumber");
        requireNonBlank(bio, "bio");
        validateYearsOfExperience(yearsOfExperience);
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Field '" + fieldName + "' must not be blank");
        }
    }

    private void validateYearsOfExperience(Double yearsOfExperience) {
        if (yearsOfExperience != null
                && (Double.isNaN(yearsOfExperience) || Double.isInfinite(yearsOfExperience) || yearsOfExperience < 0)) {
            throw new IllegalArgumentException("Field 'yearsOfExperience' must be greater than or equal to 0");
        }
    }

    private void validateUniqueness(
            String email,
            String phoneNumber,
            String linkedInURL,
            String githubInURL,
            Long excludeDeveloperId) {
        if (email != null) {
            boolean emailExists = excludeDeveloperId == null
                    ? developerRepository.existsByEmail(email)
                    : developerRepository.existsByEmailAndDeveloperIdNot(email, excludeDeveloperId);
            if (emailExists) {
                throw new IllegalStateException("Developer with email '" + email + "' already exists");
            }
        }

        if (phoneNumber != null) {
            boolean phoneExists = excludeDeveloperId == null
                    ? developerRepository.existsByPhoneNumber(phoneNumber)
                    : developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, excludeDeveloperId);
            if (phoneExists) {
                throw new IllegalStateException("Developer with phone number '" + phoneNumber + "' already exists");
            }
        }

        if (linkedInURL != null) {
            boolean linkedInExists = excludeDeveloperId == null
                    ? developerRepository.existsByLinkedInURL(linkedInURL)
                    : developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInURL, excludeDeveloperId);
            if (linkedInExists) {
                throw new IllegalStateException("Developer with LinkedIn URL '" + linkedInURL + "' already exists");
            }
        }

        if (githubInURL != null) {
            boolean githubExists = excludeDeveloperId == null
                    ? developerRepository.existsByGithubInURL(githubInURL)
                    : developerRepository.existsByGithubInURLAndDeveloperIdNot(githubInURL, excludeDeveloperId);
            if (githubExists) {
                throw new IllegalStateException("Developer with GitHub URL '" + githubInURL + "' already exists");
            }
        }
    }

    private List<Skill> resolveSkills(List<SkillRequestDto> skillRequests) {
        List<Skill> resolved = new ArrayList<>();
        if (skillRequests == null || skillRequests.isEmpty()) {
            return resolved;
        }

        Set<Long> seenIds = new HashSet<>();
        Map<String, Skill> seenByNameLower = new HashMap<>();

        for (SkillRequestDto skillRequest : skillRequests) {
            if (skillRequest == null) {
                throw new IllegalArgumentException("Skill item must not be null");
            }

            Skill skill;
            if (skillRequest.getSkillId() != null) {
                Long skillId = skillRequest.getSkillId();
                if (seenIds.contains(skillId)) {
                    continue;
                }
                skill = skillRepository.findById(skillId)
                        .orElseThrow(() -> new EntityNotFoundException("Skill not found with id: " + skillId));
            } else {
                requireNonBlank(skillRequest.getName(), "skills.name");
                String normalizedName = skillRequest.getName().trim();
                String lowerName = normalizedName.toLowerCase(Locale.ROOT);
                if (seenByNameLower.containsKey(lowerName)) {
                    continue;
                }
                Optional<Skill> existingSkill = skillRepository.findByNameIgnoreCase(normalizedName);
                if (existingSkill.isPresent()) {
                    skill = existingSkill.get();
                } else {
                    String category = trimToNull(skillRequest.getCategory());
                    skill = skillRepository.save(new Skill(
                            normalizedName,
                            category != null ? category : DEFAULT_SKILL_CATEGORY
                    ));
                }
            }

            Long resolvedId = skill.getSkillId();
            String resolvedNameKey = skill.getName() != null
                    ? skill.getName().toLowerCase(Locale.ROOT)
                    : null;

            if (resolvedId != null && !seenIds.add(resolvedId)) {
                continue;
            }
            if (resolvedNameKey != null && seenByNameLower.containsKey(resolvedNameKey)) {
                continue;
            }
            if (resolvedNameKey != null) {
                seenByNameLower.put(resolvedNameKey, skill);
            }
            resolved.add(skill);
        }

        return resolved;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
