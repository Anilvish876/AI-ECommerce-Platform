package com.anil.ecommerce.userservice.service;

import com.anil.ecommerce.userservice.dto.UserProfileRequest;
import com.anil.ecommerce.userservice.dto.UserProfileResponse;
import com.anil.ecommerce.userservice.entity.UserProfile;
import com.anil.ecommerce.userservice.exception.UserProfileAlreadyExistsException;
import com.anil.ecommerce.userservice.exception.UserProfileNotFoundException;
import com.anil.ecommerce.userservice.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileService(
            UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    @Transactional
    public UserProfileResponse createProfile(UUID userId, UserProfileRequest request) {

        if (userProfileRepository.existsByUserId(userId)) {
            throw new UserProfileAlreadyExistsException(
                    "User profile already exists for this user"
            );
        }

        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        profile.setPhoneNumber(request.phoneNumber());
        profile.setProfileImageUrl(request.profileImageUrl());
        profile.setBio(request.bio());

        UserProfile savedProfile = userProfileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new UserProfileNotFoundException(
                        "User profile not found"
                ));

        return mapToResponse(profile);
    }

    @Transactional
    public UserProfileResponse updateProfile(
            UUID userId,
            UserProfileRequest request) {

        UserProfile profile = userProfileRepository
                .findByUserId(userId)
                .orElseThrow(() -> new UserProfileNotFoundException(
                        "User profile not found"
                ));

        profile.setPhoneNumber(request.phoneNumber());
        profile.setProfileImageUrl(request.profileImageUrl());
        profile.setBio(request.bio());

        UserProfile updatedProfile =
                userProfileRepository.save(profile);

        return mapToResponse(updatedProfile);
    }

    private UserProfileResponse mapToResponse(
            UserProfile profile) {

        return new UserProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getPhoneNumber(),
                profile.getProfileImageUrl(),
                profile.getBio(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}