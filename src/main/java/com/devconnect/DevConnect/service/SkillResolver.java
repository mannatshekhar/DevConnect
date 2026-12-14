package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns the skill names sent in a request into Skill entities.
 * An existing skill is reused (name match ignores case), otherwise a new one is
 * saved with the category "General". Used by both the developer and project services.
 */
@Component
public class SkillResolver {

    private static final String DEFAULT_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        // remove blanks and duplicates like "java" and "Java"
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String name : skillNames) {
            if (name != null && !name.isBlank()) {
                uniqueNames.putIfAbsent(name.trim().toLowerCase(), name.trim());
            }
        }

        List<Skill> skills = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_CATEGORY)));
            skills.add(skill);
        }
        return skills;
    }
}
