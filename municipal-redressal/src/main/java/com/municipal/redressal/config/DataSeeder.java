package com.municipal.redressal.config;

import com.municipal.redressal.entity.Category;
import com.municipal.redressal.entity.Role;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.entity.Ward;
import com.municipal.redressal.repository.CategoryRepository;
import com.municipal.redressal.repository.UserRepository;
import com.municipal.redressal.repository.WardRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DataSeeder implements CommandLineRunner {

    private final WardRepository wardRepo;
    private final CategoryRepository categoryRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(WardRepository wardRepo,
                      CategoryRepository categoryRepo,
                      UserRepository userRepo,
                      PasswordEncoder passwordEncoder) {
        this.wardRepo = wardRepo;
        this.categoryRepo = categoryRepo;
        this.userRepo = userRepo;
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

        // Internal actor required by SlaEscalationScheduler (cannot log in manually)
        if (userRepo.findByEmail("system@local").isEmpty()) {
            User systemActor = new User();
            systemActor.setEmail("system@local");
            systemActor.setFullName("SLA Escalation System");
            systemActor.setPhone("0000000000");
            systemActor.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
            systemActor.setRole(Role.SUPERVISOR);
            systemActor.setWard(null);
            userRepo.save(systemActor);
        }
    }
}