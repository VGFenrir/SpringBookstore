package org.example.models;

import jakarta.persistence.*;
import lombok.*;
import org.example.models.DTO.UserInfo;

import java.sql.Timestamp;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "Users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String name;

    private String surname;

    private String dateOfBirth;

    @Column(name = "date_of_joining", updatable = false)
    private String dateOfJoining;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles;

    public User copy(){
        Set<Role> rolesCopy = roles == null ? new HashSet<>() : new HashSet<>(roles);
        return User.builder()
                .id(id)
                .username(username)
                .passwordHash(passwordHash)
                .name(name)
                .surname(surname)
                .dateOfBirth(dateOfBirth)
                .dateOfJoining(dateOfJoining)
                .roles(rolesCopy)
                .build();
    }

    public UserInfo toDTO() {
        return new UserInfo(
                id == null ? UUID.randomUUID().toString() : id,
                this.username,
                this.passwordHash,
                this.name,
                this.surname,
                this.dateOfBirth,
                this.dateOfJoining,
                this.roles
        );
    }
}
