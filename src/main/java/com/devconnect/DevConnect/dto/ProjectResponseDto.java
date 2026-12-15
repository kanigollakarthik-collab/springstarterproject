package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Response payload representing a project with bounded owner and member summaries.
 */
public class ProjectResponseDto {

    private Long projectId;
    private String title;
    private String description;
    private ProjectStatus status;
    private DeveloperSummaryDto owner;
    private List<ProjectMemberSummaryDto> members = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDto() {
    }

    public ProjectResponseDto(Long projectId,
                              String title,
                              String description,
                              ProjectStatus status,
                              DeveloperSummaryDto owner,
                              List<ProjectMemberSummaryDto> members,
                              LocalDateTime createdAt,
                              LocalDateTime updatedAt) {
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.owner = owner;
        this.members = members != null ? members : new ArrayList<>();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public DeveloperSummaryDto getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDto owner) {
        this.owner = owner;
    }

    public List<ProjectMemberSummaryDto> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberSummaryDto> members) {
        this.members = members != null ? members : new ArrayList<>();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
