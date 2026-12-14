package com.municipal.redressal.service;

import com.municipal.redressal.entity.Role;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.entity.Ward;
import com.municipal.redressal.repository.UserRepository;
import com.municipal.redressal.repository.WardRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final WardRepository wardRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepo,
                       WardRepository wardRepo,
                       PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.wardRepo = wardRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerCitizen(String fullName, String email, String phone, String rawPassword) {
        return registerUser(fullName, email, phone, rawPassword, Role.CITIZEN, null);
    }

    @Transactional
    public User registerUser(String fullName, String email, String phone,
                             String rawPassword, Role role, Long wardId) {
        if (userRepo.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        Ward ward = null;
        if (wardId != null) {
            ward = wardRepo.findById(wardId)
                    .orElseThrow(() -> new IllegalArgumentException("Selected ward does not exist."));
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role != null ? role : Role.CITIZEN);
        user.setWard(ward);

        return userRepo.save(user);
    }
}