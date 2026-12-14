package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Converts between Project entities and Project DTOs.
 * The owner Developer and the tech stack skills are looked up by the service
 * (through repositories) and passed in / set by it.
 */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public Project toEntity(CreateProjectRequestDTO request, Developer owner) {
        Project project = new Project();
        project.setTitle(request.getTitle().trim());
        project.setDescription(request.getDescription().trim());
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        return project;
    }

    public void applyFullUpdate(Project project, UpdateProjectRequestDTO request, Developer owner) {
        project.setTitle(request.getTitle().trim());
        project.setDescription(request.getDescription().trim());
        project.setStatus(request.getStatus());
        project.setOwner(owner);
    }

    /** owner is null when the patch does not change the owner. */
    public void applyPatch(Project project, PatchProjectRequestDTO request, Developer owner) {
        if (request.getTitle() != null) {
            project.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription().trim());
        }
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }
        if (owner != null) {
            project.setOwner(owner);
        }
    }

    public ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getProjectId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setOwner(developerMapper.toSummary(project.getOwner()));
        response.setTechStack(DeveloperMapper.skillNames(project.getTechStack()));
        response.setMemberCount(project.getMembers() == null ? 0 : project.getMembers().size());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        return response;
    }

    public List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        return projects.stream().map(this::toResponse).toList();
    }
}
