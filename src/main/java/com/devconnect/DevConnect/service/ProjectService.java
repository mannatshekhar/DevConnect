package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    public List<ProjectResponseDTO> getAllProjects();

    /*
    Throws ResourceNotFoundException (404) when the id does not exist
     */
    public ProjectResponseDTO getProjectById(Long projectId);

    /*
    Projects whose tech stack contains the skill. Empty list when nothing matches.
     */
    public List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /*
    Projects owned by the developer or where the developer is a member.
    Throws ResourceNotFoundException (404) when the developer does not exist.
     */
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    /*
    Throws 404 if the owner does not exist, 409 if the owner already has a project with this title
     */
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO);

    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO);
}
