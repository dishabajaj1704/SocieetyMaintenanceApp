package com.society.maintenance.repository;

import com.society.maintenance.model.Role;
import com.society.maintenance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByFlatNumber(String flatNumber);
    List<User> findByRole(Role role);
}
