package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.DeveloperCreateRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPatchRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPutRequestDto;
import com.devconnect.DevConnect.dto.DeveloperResponseDto;
import com.devconnect.DevConnect.dto.EnrolledProjectSummaryDto;
import com.devconnect.DevConnect.dto.ProjectSummaryDto;
import com.devconnect.DevConnect.dto.SkillSummaryDto;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Maps between Developer entities and bounded API DTOs.
 */
@Component
public class DeveloperMapper {

    public DeveloperResponseDto toResponseDto(Developer developer) {
        if (developer == null) {
            return null;
        }

        DeveloperResponseDto dto = new DeveloperResponseDto();
        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setLinkedInURL(developer.getLinkedInURL());
        dto.setGithubInURL(developer.getGithubInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setSkills(mapSkills(developer.getSkills()));
        dto.setOwnedProjects(mapOwnedProjects(developer.getOwnedProjects()));
        dto.setEnrolledProjects(mapEnrolledProjects(developer.getEnrolledProjects()));
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());
        return dto;
    }

    public List<DeveloperResponseDto> toResponseDtoList(List<Developer> developers) {
        if (developers == null) {
            return new ArrayList<>();
        }
        return developers.stream()
                .filter(Objects::nonNull)
                .map(this::toResponseDto)
                .toList();
    }

    public Developer toNewEntity(DeveloperCreateRequestDto dto, List<Skill> resolvedSkills) {
        Developer developer = new Developer();
        developer.setName(trimToNull(dto.getName()));
        developer.setEmail(trimToNull(dto.getEmail()));
        developer.setPhoneNumber(trimToNull(dto.getPhoneNumber()));
        developer.setBio(trimToNull(dto.getBio()));
        developer.setCity(trimToNull(dto.getCity()));
        developer.setLinkedInURL(trimToNull(dto.getLinkedInURL()));
        developer.setGithubInURL(trimToNull(dto.getGithubInURL()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setSkills(resolvedSkills != null ? resolvedSkills : new ArrayList<>());
        return developer;
    }

    public void applyPut(Developer existing, DeveloperPutRequestDto dto, List<Skill> resolvedSkills) {
        existing.setName(trimToNull(dto.getName()));
        existing.setEmail(trimToNull(dto.getEmail()));
        existing.setPhoneNumber(trimToNull(dto.getPhoneNumber()));
        existing.setBio(trimToNull(dto.getBio()));
        existing.setCity(trimToNull(dto.getCity()));
        existing.setLinkedInURL(trimToNull(dto.getLinkedInURL()));
        existing.setGithubInURL(trimToNull(dto.getGithubInURL()));
        existing.setYearsOfExperience(dto.getYearsOfExperience());
        existing.setSkills(resolvedSkills != null ? resolvedSkills : new ArrayList<>());
        existing.setUpdatedAt(LocalDateTime.now());
    }

    public void applyPatch(Developer existing, DeveloperPatchRequestDto dto, List<Skill> resolvedSkillsOrNull) {
        if (dto.getName() != null) {
            existing.setName(dto.getName().trim());
        }
        if (dto.getEmail() != null) {
            existing.setEmail(dto.getEmail().trim());
        }
        if (dto.getPhoneNumber() != null) {
            existing.setPhoneNumber(dto.getPhoneNumber().trim());
        }
        if (dto.getBio() != null) {
            existing.setBio(dto.getBio().trim());
        }
        if (dto.getCity() != null) {
            existing.setCity(trimToNull(dto.getCity()));
        }
        if (dto.getLinkedInURL() != null) {
            existing.setLinkedInURL(trimToNull(dto.getLinkedInURL()));
        }
        if (dto.getGithubInURL() != null) {
            existing.setGithubInURL(trimToNull(dto.getGithubInURL()));
        }
        if (dto.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (resolvedSkillsOrNull != null) {
            existing.setSkills(resolvedSkillsOrNull);
        }
        existing.setUpdatedAt(LocalDateTime.now());
    }

    private List<SkillSummaryDto> mapSkills(List<Skill> skills) {
        if (skills == null) {
            return new ArrayList<>();
        }
        return skills.stream()
                .filter(Objects::nonNull)
                .map(skill -> new SkillSummaryDto(
                        skill.getSkillId(),
                        skill.getName(),
                        skill.getCategory()
                ))
                .toList();
    }

    private List<ProjectSummaryDto> mapOwnedProjects(List<Project> ownedProjects) {
        if (ownedProjects == null) {
            return new ArrayList<>();
        }
        return ownedProjects.stream()
                .filter(Objects::nonNull)
                .map(project -> new ProjectSummaryDto(
                        project.getProjectId(),
                        project.getTitle(),
                        project.getStatus()
                ))
                .toList();
    }

    private List<EnrolledProjectSummaryDto> mapEnrolledProjects(List<ProjectMember> enrolledProjects) {
        if (enrolledProjects == null) {
            return new ArrayList<>();
        }
        return enrolledProjects.stream()
                .filter(Objects::nonNull)
                .map(member -> {
                    Project project = member.getProject();
                    return new EnrolledProjectSummaryDto(
                            project != null ? project.getProjectId() : null,
                            project != null ? project.getTitle() : null,
                            project != null ? project.getStatus() : null,
                            member.getMemberRole(),
                            member.getJoinedAt()
                    );
                })
                .toList();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
