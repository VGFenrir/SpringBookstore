package org.example.repositories.implementation;

import lombok.RequiredArgsConstructor;
import org.example.models.Role;
import org.example.repositories.JPA.RolesJpaRepo;
import org.example.repositories.RolesRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RolesRepoAdapter implements RolesRepo {
    private final RolesJpaRepo delegate;

    @Override
    public List<Role> findAll() {
        return delegate.findAll();
    }

    @Override
    public Optional<Role> findById(String id) {
        return delegate.findById(id);
    }

    @Override
    public Optional<Role> findByName(String name) {
        return delegate.findByName(name);
    }

    @Override
    public Role save(Role role) {
        if (role.getId().isBlank()){
            role.setId(UUID.randomUUID().toString());
        }
        return delegate.save(role);
    }
}
