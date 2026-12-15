package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.MemberRole;

/**
 * Request payload item representing a developer membership assignment on a project.
 */
public class ProjectMemberRequestDto {

    private Long developerId;
    private MemberRole memberRole;

    public ProjectMemberRequestDto() {
    }

    public ProjectMemberRequestDto(Long developerId, MemberRole memberRole) {
        this.developerId = developerId;
        this.memberRole = memberRole;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }
}
