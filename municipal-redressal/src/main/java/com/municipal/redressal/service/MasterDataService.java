package com.municipal.redressal.service;

import com.municipal.redressal.entity.Category;
import com.municipal.redressal.entity.Role;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.entity.Ward;
import com.municipal.redressal.repository.CategoryRepository;
import com.municipal.redressal.repository.UserRepository;
import com.municipal.redressal.repository.WardRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MasterDataService {

    private final WardRepository wardRepo;
    private final CategoryRepository categoryRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public MasterDataService(WardRepository wardRepo,
                             CategoryRepository categoryRepo,
                             UserRepository userRepo,
                             PasswordEncoder passwordEncoder) {
        this.wardRepo = wardRepo;
        this.categoryRepo = categoryRepo;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // --- Ward CRUD ---
    public List<Ward> getAllWards() {
        return wardRepo.findAll();
    }

    public Ward getWardById(Long id) {
        return wardRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ward not found: " + id));
    }

    public Ward saveWard(Ward ward) {
        return wardRepo.save(ward);
    }

    public void deleteWard(Long id) {
        wardRepo.deleteById(id);
    }

    // --- Category CRUD ---
    public List<Category> getAllCategories() {
        return categoryRepo.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
    }

    public Category saveCategory(Category category) {
        return categoryRepo.save(category);
    }

    public void deleteCategory(Long id) {
        categoryRepo.deleteById(id);
    }

    // --- Staff (Engineer & Supervisor) Management ---
    public List<User> getStaffUsers() {
        List<User> staff = new ArrayList<>();
        staff.addAll(userRepo.findByRole(Role.ENGINEER));
        staff.addAll(userRepo.findByRole(Role.SUPERVISOR));
        return staff;
    }

    public User createStaffUser(String fullName,
                                String email,
                                String phone,
                                String rawPassword,
                                Role role,
                                Long wardId) {
        String cleanEmail = email.trim().toLowerCase();
        if (userRepo.findByEmail(cleanEmail).isPresent()) {
            throw new IllegalArgumentException("Email is already registered.");
        }
        if (role == Role.CITIZEN) {
            throw new IllegalArgumentException("Citizens must register via the public sign-up page.");
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(cleanEmail);
        user.setPhone(phone != null ? phone.trim() : "");
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        if (wardId != null) {
            user.setWard(getWardById(wardId));
        }
        return userRepo.save(user);
    }
}