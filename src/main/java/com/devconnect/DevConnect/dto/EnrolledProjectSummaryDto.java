package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;

/**
 * Bounded summary view of a developer's enrollment in a project.
 */
public class EnrolledProjectSummaryDto {

    private Long projectId;
    private String title;
    private ProjectStatus status;
    private MemberRole memberRole;
    private LocalDateTime joinedAt;

    public EnrolledProjectSummaryDto() {
    }

    public EnrolledProjectSummaryDto(Long projectId, String title, ProjectStatus status,
                                     MemberRole memberRole, LocalDateTime joinedAt) {
        this.projectId = projectId;
        this.title = title;
        this.status = status;
        this.memberRole = memberRole;
        this.joinedAt = joinedAt;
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

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
