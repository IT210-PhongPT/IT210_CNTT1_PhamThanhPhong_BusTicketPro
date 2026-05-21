package com.re.buswebapp.service;

import com.re.buswebapp.dto.request.ProfileUpdateRequest;
import com.re.buswebapp.entity.User;
import com.re.buswebapp.entity.UserProfile;
import com.re.buswebapp.repository.UserProfileRepository;
import com.re.buswebapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    public ProfileService(UserRepository userRepository,
                          UserProfileRepository userProfileRepository) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
    }

    public UserProfile getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
        return userProfileRepository.findByUserId(user.getId())
                .orElse(new UserProfile());
    }

    @Transactional
    public void updateProfile(String username, ProfileUpdateRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));

        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserProfile p = new UserProfile();
                    p.setUser(user);
                    return p;
                });

        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setEmail(request.getEmail());
        profile.setAddress(request.getAddress());
        userProfileRepository.save(profile);
    }
}