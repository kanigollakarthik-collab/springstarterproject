package com.devconnect.DevConnect.dto;

/**
 * Bounded summary view of a developer used inside project responses.
 */
public class DeveloperSummaryDto {

    private Long developerId;
    private String name;
    private String email;
    private String city;

    public DeveloperSummaryDto() {
    }

    public DeveloperSummaryDto(Long developerId, String name, String email, String city) {
        this.developerId = developerId;
        this.name = name;
        this.email = email;
        this.city = city;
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

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
