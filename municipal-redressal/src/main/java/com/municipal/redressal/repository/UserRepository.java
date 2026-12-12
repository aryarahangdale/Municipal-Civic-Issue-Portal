package com.municipal.redressal.repository;

import com.municipal.redressal.entity.Role;
import com.municipal.redressal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByRole(Role role);
    List<User> findByRoleAndWardId(Role role, Long wardId);
}
