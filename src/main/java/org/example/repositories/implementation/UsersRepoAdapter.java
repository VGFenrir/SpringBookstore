package org.example.repositories.implementation;

import lombok.RequiredArgsConstructor;
import org.example.models.Role;
import org.example.models.User;
import org.example.repositories.JPA.UsersJpaRepo;
import org.example.repositories.UsersRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UsersRepoAdapter implements UsersRepo {

    private final UsersJpaRepo delegate;

    @Override
    public List<User> findAll() {
        return delegate.findAll();
    }

    @Override
    public Optional<User> findById(String id) {
        return delegate.findById(id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return delegate.findByUsername(username);
    }

    @Override
    public User save(User user) {
//        if(user.getId().isBlank()){
//            user.setId(UUID.randomUUID().toString());
//        }

        return delegate.save(user);
    }

    @Override
    public void remove(User user) {
        delegate.delete(user);
    }
}
