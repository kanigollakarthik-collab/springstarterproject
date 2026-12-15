package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.DeveloperSummaryDto;
import com.devconnect.DevConnect.dto.ProjectMemberSummaryDto;
import com.devconnect.DevConnect.dto.ProjectResponseDto;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Maps {@link Project} JPA entities to bounded {@link ProjectResponseDto} responses.
 */
@Component
public class ProjectMapper {

    public ProjectResponseDto toResponseDto(Project project) {
        if (project == null) {
            return null;
        }

        ProjectResponseDto dto = new ProjectResponseDto();
        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setOwner(toOwnerSummary(project.getOwner()));
        dto.setMembers(toMemberSummaries(project.getMembers()));
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        return dto;
    }

    public List<ProjectResponseDto> toResponseDtoList(List<Project> projects) {
        if (projects == null) {
            return new ArrayList<>();
        }
        return projects.stream()
                .filter(Objects::nonNull)
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    private DeveloperSummaryDto toOwnerSummary(Developer owner) {
        if (owner == null) {
            return null;
        }
        return new DeveloperSummaryDto(
                owner.getDeveloperId(),
                owner.getName(),
                owner.getEmail(),
                owner.getCity()
        );
    }

    private List<ProjectMemberSummaryDto> toMemberSummaries(List<ProjectMember> members) {
        if (members == null) {
            return new ArrayList<>();
        }
        return members.stream()
                .filter(Objects::nonNull)
                .map(this::toMemberSummary)
                .collect(Collectors.toList());
    }

    private ProjectMemberSummaryDto toMemberSummary(ProjectMember member) {
        Developer developer = member.getDeveloper();
        return new ProjectMemberSummaryDto(
                member.getId(),
                developer != null ? developer.getDeveloperId() : null,
                developer != null ? developer.getName() : null,
                developer != null ? developer.getEmail() : null,
                member.getMemberRole(),
                member.getJoinedAt()
        );
    }
}
