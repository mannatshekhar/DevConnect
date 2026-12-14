package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillResolver skillResolver;

    ProjectServiceImpl(ProjectRepository projectRepository,
                       DeveloperRepository developerRepository,
                       ProjectMapper projectMapper,
                       SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectMapper.toResponseList(projectRepository.findProjectsBySkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // unknown developer -> 404, known developer with no projects -> empty list
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", developerId);
        }
        return projectMapper.toResponseList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = findOwnerOrThrow(requestDTO.getOwnerId());
        checkDuplicateTitle(null, owner.getDeveloperId(), requestDTO.getTitle().trim());

        Project project = projectMapper.toEntity(requestDTO, owner);
        project.setTechStack(skillResolver.resolve(requestDTO.getTechStack()));

        Project savedProject = projectRepository.save(project);
        return projectMapper.toResponse(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project project = findProjectOrThrow(projectId);
        Developer owner = findOwnerOrThrow(requestDTO.getOwnerId());
        checkDuplicateTitle(projectId, owner.getDeveloperId(), requestDTO.getTitle().trim());

        projectMapper.applyFullUpdate(project, requestDTO, owner);
        project.setTechStack(skillResolver.resolve(requestDTO.getTechStack()));

        // saveAndFlush so @PreUpdate runs now and the response has the new updatedAt
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project project = findProjectOrThrow(projectId);

        Developer newOwner = null;
        if (requestDTO.getOwnerId() != null) {
            newOwner = findOwnerOrThrow(requestDTO.getOwnerId());
        }

        // the duplicate rule is checked on the values the project will have after the patch
        if (requestDTO.getTitle() != null || newOwner != null) {
            Long ownerId = newOwner != null ? newOwner.getDeveloperId() : project.getOwner().getDeveloperId();
            String title = requestDTO.getTitle() != null ? requestDTO.getTitle().trim() : project.getTitle();
            checkDuplicateTitle(projectId, ownerId, title);
        }

        projectMapper.applyPatch(project, requestDTO, newOwner);
        if (requestDTO.getTechStack() != null) {
            project.setTechStack(skillResolver.resolve(requestDTO.getTechStack()));
        }

        // saveAndFlush so @PreUpdate runs now and the response has the new updatedAt
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── helpers ──────────────────────────────────────────────────

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
    }

    // the owner id from the request is resolved through the repository before it is assigned
    private Developer findOwnerOrThrow(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", ownerId));
    }

    // Rule: one developer cannot own two projects with the same title (ignoring case)
    private void checkDuplicateTitle(Long currentProjectId, Long ownerId, String title) {
        projectRepository.findByOwnerDeveloperIdAndTitleIgnoreCase(ownerId, title)
                .filter(existing -> !existing.getProjectId().equals(currentProjectId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Developer " + ownerId + " already owns a project titled '" + title + "'");
                });
    }
}
