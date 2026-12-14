package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Small, bounded view of a developer. Used inside project responses (as the owner)
 * so we never return the full Developer entity / its relationships.
 */
@JsonPropertyOrder({"id", "name", "email"})
public class DeveloperSummaryDTO {

    private Long id;
    private String name;
    private String email;

    public DeveloperSummaryDTO() {
    }

    public DeveloperSummaryDTO(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
