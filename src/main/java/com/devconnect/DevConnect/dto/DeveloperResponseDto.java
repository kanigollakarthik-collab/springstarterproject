package com.devconnect.DevConnect.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Response payload representing a developer profile with bounded skill and project summaries.
 */
public class DeveloperResponseDto {

    private Long developerId;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;
    private List<SkillSummaryDto> skills = new ArrayList<>();
    private List<ProjectSummaryDto> ownedProjects = new ArrayList<>();
    private List<EnrolledProjectSummaryDto> enrolledProjects = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponseDto() {
    }

    public DeveloperResponseDto(
            Long developerId,
            String name,
            String email,
            String phoneNumber,
            String bio,
            String city,
            String linkedInURL,
            String githubInURL,
            Double yearsOfExperience,
            List<SkillSummaryDto> skills,
            List<ProjectSummaryDto> ownedProjects,
            List<EnrolledProjectSummaryDto> enrolledProjects,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.developerId = developerId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.city = city;
        this.linkedInURL = linkedInURL;
        this.githubInURL = githubInURL;
        this.yearsOfExperience = yearsOfExperience;
        this.skills = skills != null ? skills : new ArrayList<>();
        this.ownedProjects = ownedProjects != null ? ownedProjects : new ArrayList<>();
        this.enrolledProjects = enrolledProjects != null ? enrolledProjects : new ArrayList<>();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public void setGithubInURL(String githubInURL) {
        this.githubInURL = githubInURL;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<SkillSummaryDto> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillSummaryDto> skills) {
        this.skills = skills != null ? skills : new ArrayList<>();
    }

    public List<ProjectSummaryDto> getOwnedProjects() {
        return ownedProjects;
    }

    public void setOwnedProjects(List<ProjectSummaryDto> ownedProjects) {
        this.ownedProjects = ownedProjects != null ? ownedProjects : new ArrayList<>();
    }

    public List<EnrolledProjectSummaryDto> getEnrolledProjects() {
        return enrolledProjects;
    }

    public void setEnrolledProjects(List<EnrolledProjectSummaryDto> enrolledProjects) {
        this.enrolledProjects = enrolledProjects != null ? enrolledProjects : new ArrayList<>();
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
