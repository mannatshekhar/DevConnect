package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    /*
    Returns all the developers present in the database
     */
    public List<DeveloperResponseDTO> getAllDevelopers();

    /*
    Throws ResourceNotFoundException (404) when the id does not exist
     */
    public DeveloperResponseDTO getDeveloperByID(Long developerId);

    /*
    Developers having the given skill. Empty list when nobody matches.
     */
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    /*
    Throws DuplicateResourceException (409) for an email / phone / GitHub / LinkedIn already in use
     */
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    /*
    Full update (PUT)
     */
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);

    /*
    Partial update (PATCH) - only the fields sent are changed
     */
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);

}
