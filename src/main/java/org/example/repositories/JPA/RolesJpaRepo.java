package org.example.repositories.JPA;

import org.example.models.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolesJpaRepo extends JpaRepository<Role, String> {
    Optional<Role> findByName(String name);
}
