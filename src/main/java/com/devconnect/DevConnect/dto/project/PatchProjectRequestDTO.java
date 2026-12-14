package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} (partial update).
 *
 * Every field is optional:
 *  - omitted OR explicit null = keep the current value
 *    (all project columns are required, so none of them can be cleared)
 *  - techStack: omitted/null = unchanged, [] = remove all, list = replace
 *  - ownerId: moves the project to another existing developer
 */
public class PatchProjectRequestDTO {

    @Pattern(regexp = "(?s).*\\S.*", message = "Title must not be blank")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private ProjectStatus status;

    private Long ownerId;

    private List<String> techStack;

    public PatchProjectRequestDTO() {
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

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }
}
