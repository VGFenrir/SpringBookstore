package org.example.repositories.JPA;

import org.example.models.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersJpaRepo extends JpaRepository<User,String> {
    @EntityGraph(attributePaths = "roles")
    Optional<User> findByUsername(String username);
}
