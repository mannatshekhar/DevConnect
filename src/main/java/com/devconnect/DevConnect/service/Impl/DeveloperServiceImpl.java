package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillResolver skillResolver;

    DeveloperServiceImpl(DeveloperRepository developerRepository,
                         DeveloperMapper developerMapper,
                         SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillResolver = skillResolver;
    }


    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();
        return developerMapper.toResponseList(allDevelopers);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        // findById returns Optional.empty() for an unknown id
        // (getReferenceById only fails later, when a field is read)
        Developer developer = findDeveloperOrThrow(developerId);
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        List<Developer> developersWithSkill = developerRepository.findDevelopersBySkill(skill.trim());
        return developerMapper.toResponseList(developersWithSkill);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        //Duplicate Check
        checkDuplicates(null,
                DeveloperMapper.normalizeEmail(requestDTO.getEmail()),
                requestDTO.getPhoneNumber().trim(),
                requestDTO.getGithubUrl(),
                requestDTO.getLinkedinUrl());

        Developer newDeveloper = developerMapper.toEntity(requestDTO);
        newDeveloper.setSkills(skillResolver.resolve(requestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return developerMapper.toResponse(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloperOrThrow(developerId);

        // checks are done before changing the entity, so Hibernate never tries
        // to flush a duplicate value into the unique columns
        checkDuplicates(developerId,
                DeveloperMapper.normalizeEmail(requestDTO.getEmail()),
                requestDTO.getPhoneNumber().trim(),
                requestDTO.getGithubUrl(),
                requestDTO.getLinkedinUrl());

        developerMapper.applyFullUpdate(developer, requestDTO);
        developer.setSkills(skillResolver.resolve(requestDTO.getSkills()));

        // saveAndFlush so @PreUpdate runs now and the response has the new updatedAt
        Developer savedDeveloper = developerRepository.saveAndFlush(developer);
        return developerMapper.toResponse(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloperOrThrow(developerId);

        // only the fields that are being changed need a duplicate check
        checkDuplicates(developerId,
                DeveloperMapper.normalizeEmail(requestDTO.getEmail()),
                requestDTO.getPhoneNumber() == null ? null : requestDTO.getPhoneNumber().trim(),
                requestDTO.getGithubUrl(),
                requestDTO.getLinkedinUrl());

        developerMapper.applyPatch(developer, requestDTO);
        if (requestDTO.getSkills() != null) {
            developer.setSkills(skillResolver.resolve(requestDTO.getSkills()));
        }

        // saveAndFlush so @PreUpdate runs now and the response has the new updatedAt
        Developer savedDeveloper = developerRepository.saveAndFlush(developer);
        return developerMapper.toResponse(savedDeveloper);
    }

    // ─── helpers ──────────────────────────────────────────────────

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", developerId));
    }

    /**
     * Unique columns: email, phone_number, github_url, linkedin_url.
     * A null / blank value is skipped. currentId is the developer being updated
     * (null on create) so a developer never conflicts with itself.
     */
    private void checkDuplicates(Long currentId, String email, String phoneNumber,
                                 String githubUrl, String linkedinUrl) {
        if (email != null && takenByAnother(developerRepository.findByEmail(email), currentId)) {
            throw new DuplicateResourceException("A developer with email " + email + " already exists");
        }
        if (phoneNumber != null && takenByAnother(developerRepository.findByPhoneNumber(phoneNumber), currentId)) {
            throw new DuplicateResourceException("A developer with phone number " + phoneNumber + " already exists");
        }
        if (githubUrl != null && !githubUrl.isBlank()
                && takenByAnother(developerRepository.findByGithubInURL(githubUrl.trim()), currentId)) {
            throw new DuplicateResourceException("GitHub URL " + githubUrl.trim() + " is already used by another developer");
        }
        if (linkedinUrl != null && !linkedinUrl.isBlank()
                && takenByAnother(developerRepository.findByLinkedInURL(linkedinUrl.trim()), currentId)) {
            throw new DuplicateResourceException("LinkedIn URL " + linkedinUrl.trim() + " is already used by another developer");
        }
    }

    private boolean takenByAnother(Optional<Developer> existing, Long currentId) {
        return existing.isPresent() && !existing.get().getDeveloperId().equals(currentId);
    }
}
