package com.ktbg.health.service;

import com.ktbg.health.model.entity.HealthProfile;
import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.repository.HealthProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class HealthProfileService {

    private final HealthProfileRepository profileRepository;

    public HealthProfileService(HealthProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public HealthProfile getOrCreate(Long userId) {
        return profileRepository.findByUserId(userId).orElseGet(() -> {
            HealthProfile profile = new HealthProfile();
            profile.setUserId(userId);
            return profileRepository.save(profile);
        });
    }

    @Transactional
    public HealthProfile save(Long userId, HealthProfile input) {
        if (input.getHeightCm() != null && (input.getHeightCm().compareTo(BigDecimal.valueOf(50)) < 0
                || input.getHeightCm().compareTo(BigDecimal.valueOf(250)) > 0)) {
            throw new BusinessException("身高请填写50至250cm之间的数值");
        }
        HealthProfile profile = getOrCreate(userId);
        profile.setGender(input.getGender());
        profile.setBirthDate(input.getBirthDate());
        profile.setHeightCm(input.getHeightCm());
        profile.setInitialWeightKg(input.getInitialWeightKg());
        profile.setMedicalNote(input.getMedicalNote());
        return profileRepository.save(profile);
    }
}

