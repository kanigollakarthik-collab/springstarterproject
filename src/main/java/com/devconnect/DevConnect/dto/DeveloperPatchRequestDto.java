package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Request payload for partially updating an existing developer profile via PATCH.
 * <p>
 * Omitted or explicit {@code null} fields leave existing values unchanged.
 * An empty list {@code []} for {@code skills} clears existing skills, while
 * {@code null} leaves existing skills unchanged. Use PUT to clear nullable scalar fields.
 */
public class DeveloperPatchRequestDto {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;
    private List<SkillRequestDto> skills;

    public DeveloperPatchRequestDto() {
    }

    public DeveloperPatchRequestDto(
            String name,
            String email,
            String phoneNumber,
            String bio,
            String city,
            String linkedInURL,
            String githubInURL,
            Double yearsOfExperience,
            List<SkillRequestDto> skills) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.city = city;
        this.linkedInURL = linkedInURL;
        this.githubInURL = githubInURL;
        this.yearsOfExperience = yearsOfExperience;
        this.skills = skills;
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

    public List<SkillRequestDto> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillRequestDto> skills) {
        this.skills = skills;
    }
}
