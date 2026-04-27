package com.omkar.internship.service;

import com.omkar.internship.entity.Skill;
import com.omkar.internship.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class SkillResolverService {

    @Autowired
    private SkillRepository skillRepository;

    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null) {
            return Collections.emptyList();
        }

        Set<String> normalizedNames = new LinkedHashSet<>();
        for (String skillName : skillNames) {
            if (skillName == null) {
                continue;
            }

            String normalized = skillName.trim().toLowerCase(Locale.ENGLISH);
            if (!normalized.isBlank()) {
                normalizedNames.add(normalized);
            }
        }

        return normalizedNames.stream()
                .map(this::findOrCreateSkill)
                .collect(java.util.stream.Collectors.toList());
    }

    private Skill findOrCreateSkill(String normalizedName) {
        return skillRepository.findByName(normalizedName)
                .orElseGet(() -> skillRepository.save(new Skill(null, normalizedName)));
    }
}
