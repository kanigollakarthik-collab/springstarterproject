package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Request payload for partial update of an existing project via PATCH.
 *
 * <p>Omitted or explicit {@code null} fields remain unchanged.
 * Passing an empty list ({@code []}) for {@code members} clears all project members.
 * Use PUT ({@link ProjectPutRequestDto}) for full replacement.</p>
 */
public class ProjectPatchRequestDto {

    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private List<ProjectMemberRequestDto> members;

    public ProjectPatchRequestDto() {
    }

    public ProjectPatchRequestDto(String title,
                                  String description,
                                  ProjectStatus status,
                                  Long ownerId,
                                  List<ProjectMemberRequestDto> members) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.ownerId = ownerId;
        this.members = members;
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<ProjectMemberRequestDto> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDto> members) {
        this.members = members;
    }
}
