package com.municipal.redressal.config;

import com.municipal.redressal.entity.*;
import com.municipal.redressal.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final WardRepository wardRepo;
    private final CategoryRepository categoryRepo;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepo, WardRepository wardRepo,
                      CategoryRepository categoryRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.wardRepo = wardRepo;
        this.categoryRepo = categoryRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (wardRepo.count() == 0) {
            wardRepo.save(new Ward("W-01", "North Zone"));
            wardRepo.save(new Ward("W-02", "South Zone"));
            wardRepo.save(new Ward("W-03", "Central Zone"));
        }

        if (categoryRepo.count() == 0) {
            categoryRepo.save(new Category("Pothole", 48));
            categoryRepo.save(new Category("Broken Streetlight", 24));
            categoryRepo.save(new Category("Water Leakage", 12));
            categoryRepo.save(new Category("Missed Waste Collection", 24));
        }

        if (userRepo.count() == 0) {
            Ward w1 = wardRepo.findByWardCode("W-01").orElseThrow();

            User citizen = new User();
            citizen.setFullName("Aarav Citizen");
            citizen.setEmail("citizen@test.com");
            citizen.setPhone("9876543210");
            citizen.setPasswordHash(passwordEncoder.encode("pass123"));
            citizen.setRole(Role.CITIZEN);
            userRepo.save(citizen);

            User supervisor = new User();
            supervisor.setFullName("Priya Supervisor");
            supervisor.setEmail("supervisor@test.com");
            supervisor.setPhone("9876543211");
            supervisor.setPasswordHash(passwordEncoder.encode("pass123"));
            supervisor.setRole(Role.SUPERVISOR);
            supervisor.setWard(w1);
            userRepo.save(supervisor);

            User engineer = new User();
            engineer.setFullName("Rohan Engineer");
            engineer.setEmail("engineer@test.com");
            engineer.setPhone("9876543212");
            engineer.setPasswordHash(passwordEncoder.encode("pass123"));
            engineer.setRole(Role.ENGINEER);
            engineer.setWard(w1);
            userRepo.save(engineer);

            User systemUser = new User();
            systemUser.setFullName("SLA System Escalator");
            systemUser.setEmail("system@local");
            systemUser.setPasswordHash(passwordEncoder.encode("system123"));
            systemUser.setRole(Role.SUPERVISOR);
            userRepo.save(systemUser);
        }
    }
}
