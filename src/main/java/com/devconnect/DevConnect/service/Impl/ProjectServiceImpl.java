package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.ProjectCreateRequestDto;
import com.devconnect.DevConnect.dto.ProjectMemberRequestDto;
import com.devconnect.DevConnect.dto.ProjectPatchRequestDto;
import com.devconnect.DevConnect.dto.ProjectPutRequestDto;
import com.devconnect.DevConnect.dto.ProjectResponseDto;
import jakarta.persistence.EntityNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Default implementation of {@link ProjectService} handling project validation,
 * persistence, and in-place membership synchronization.
 */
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
    @Transactional
    public ProjectResponseDto createProject(ProjectCreateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Project request body must not be null");
        }
        String title = requireNonBlank(request.getTitle(), "Project title");
        String description = requireNonBlank(request.getDescription(), "Project description");
        if (request.getOwnerId() == null) {
            throw new IllegalArgumentException("Owner ID is required");
        }

        List<ValidatedMemberInput> validatedMembers = validateMemberInputs(request.getMembers());
        Developer owner = findDeveloperOrThrow(request.getOwnerId());
        List<ResolvedMember> desiredMembers = resolveMemberDevelopers(validatedMembers);

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        syncProjectMembers(project, desiredMembers);

        Project saved = projectRepository.save(project);
        return projectMapper.toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getAllProjects() {
        return projectMapper.toResponseDtoList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDto getProjectById(Long projectId) {
        if (projectId == null) {
            throw new IllegalArgumentException("Project ID must not be null");
        }
        return projectMapper.toResponseDto(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional
    public ProjectResponseDto replaceProject(Long projectId, ProjectPutRequestDto request) {
        if (projectId == null) {
            throw new IllegalArgumentException("Project ID must not be null");
        }
        if (request == null) {
            throw new IllegalArgumentException("Project request body must not be null");
        }
        String title = requireNonBlank(request.getTitle(), "Project title");
        String description = requireNonBlank(request.getDescription(), "Project description");
        if (request.getStatus() == null) {
            throw new IllegalArgumentException("Project status is required");
        }
        if (request.getOwnerId() == null) {
            throw new IllegalArgumentException("Owner ID is required");
        }

        List<ValidatedMemberInput> validatedMembers = validateMemberInputs(request.getMembers());

        Project existing = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(request.getOwnerId());
        List<ResolvedMember> desiredMembers = resolveMemberDevelopers(validatedMembers);

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setStatus(request.getStatus());
        existing.setOwner(owner);
        syncProjectMembers(existing, desiredMembers);
        existing.setUpdatedAt(LocalDateTime.now());

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDto updateProject(Long projectId, ProjectPatchRequestDto request) {
        if (projectId == null) {
            throw new IllegalArgumentException("Project ID must not be null");
        }
        if (request == null) {
            throw new IllegalArgumentException("Project request body must not be null");
        }

        String newTitle = request.getTitle() != null
                ? requireNonBlank(request.getTitle(), "Project title")
                : null;
        String newDescription = request.getDescription() != null
                ? requireNonBlank(request.getDescription(), "Project description")
                : null;
        List<ValidatedMemberInput> validatedMembers = request.getMembers() != null
                ? validateMemberInputs(request.getMembers())
                : null;

        Project existing = findProjectOrThrow(projectId);

        if (newTitle != null) {
            existing.setTitle(newTitle);
        }
        if (newDescription != null) {
            existing.setDescription(newDescription);
        }
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        if (request.getOwnerId() != null) {
            Developer owner = findDeveloperOrThrow(request.getOwnerId());
            existing.setOwner(owner);
        }
        if (validatedMembers != null) {
            List<ResolvedMember> desiredMembers = resolveMemberDevelopers(validatedMembers);
            syncProjectMembers(existing, desiredMembers);
        }
        existing.setUpdatedAt(LocalDateTime.now());

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill query parameter must not be blank");
        }
        return projectMapper.toResponseDtoList(projectRepository.findProjectsBySkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getProjectsByDeveloperId(Long developerId) {
        if (developerId == null) {
            throw new IllegalArgumentException("Developer ID must not be null");
        }
        if (!developerRepository.existsById(developerId)) {
            throw new EntityNotFoundException("Developer not found with id: " + developerId);
        }
        return projectMapper.toResponseDtoList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new EntityNotFoundException("Developer not found with id: " + developerId));
    }

    private List<ValidatedMemberInput> validateMemberInputs(List<ProjectMemberRequestDto> members) {
        if (members == null || members.isEmpty()) {
            return Collections.emptyList();
        }
        List<ValidatedMemberInput> result = new ArrayList<>(members.size());
        Set<Long> seenDeveloperIds = new HashSet<>();

        for (ProjectMemberRequestDto memberDto : members) {
            if (memberDto == null) {
                throw new IllegalArgumentException("Project member entry must not be null");
            }
            Long developerId = memberDto.getDeveloperId();
            if (developerId == null) {
                throw new IllegalArgumentException("Member developerId is required");
            }
            if (!seenDeveloperIds.add(developerId)) {
                throw new IllegalStateException("Duplicate developerId in project members: " + developerId);
            }
            MemberRole role = memberDto.getMemberRole() != null
                    ? memberDto.getMemberRole()
                    : MemberRole.CONTRIBUTOR;
            result.add(new ValidatedMemberInput(developerId, role));
        }
        return result;
    }

    private List<ResolvedMember> resolveMemberDevelopers(List<ValidatedMemberInput> validatedMembers) {
        if (validatedMembers.isEmpty()) {
            return Collections.emptyList();
        }
        List<ResolvedMember> resolved = new ArrayList<>(validatedMembers.size());
        for (ValidatedMemberInput input : validatedMembers) {
            Developer developer = findDeveloperOrThrow(input.developerId());
            resolved.add(new ResolvedMember(developer, input.role()));
        }
        return resolved;
    }

    /**
     * Reconciles the managed member collection in-place so existing rows retain their primary key
     * and {@code joinedAt} timestamp without triggering unique-constraint violations on flush.
     */
    private void syncProjectMembers(Project project, List<ResolvedMember> desiredMembers) {
        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        List<ProjectMember> existingMembers = project.getMembers();

        Map<Long, ResolvedMember> desiredByDevId = new LinkedHashMap<>();
        for (ResolvedMember desired : desiredMembers) {
            desiredByDevId.put(desired.developer().getDeveloperId(), desired);
        }

        Map<Long, ProjectMember> existingByDevId = new HashMap<>();
        Iterator<ProjectMember> iterator = existingMembers.iterator();
        while (iterator.hasNext()) {
            ProjectMember existingMember = iterator.next();
            Long existingDevId = existingMember.getDeveloper() != null
                    ? existingMember.getDeveloper().getDeveloperId()
                    : null;
            if (existingDevId == null || !desiredByDevId.containsKey(existingDevId)) {
                iterator.remove();
            } else {
                existingByDevId.put(existingDevId, existingMember);
            }
        }

        for (ResolvedMember desired : desiredByDevId.values()) {
            Long devId = desired.developer().getDeveloperId();
            ProjectMember existingMember = existingByDevId.get(devId);
            if (existingMember != null) {
                existingMember.setMemberRole(desired.role());
            } else {
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(desired.developer());
                newMember.setMemberRole(desired.role());
                existingMembers.add(newMember);
            }
        }
    }

    private record ValidatedMemberInput(Long developerId, MemberRole role) {
    }

    private record ResolvedMember(Developer developer, MemberRole role) {
    }
}
