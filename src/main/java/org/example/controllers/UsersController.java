package org.example.controllers;

import lombok.RequiredArgsConstructor;
import org.example.models.DTO.UserInfo;
import org.example.models.User;
import org.example.services.UserManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/users")
@RequiredArgsConstructor
public class UsersController {

    private final UserManagementService userManagementService;

    @GetMapping
    public List<User> list(@AuthenticationPrincipal UserDetails userDetails){
        String login = userDetails.getUsername();
        Optional<User> userOpt = userManagementService.getUserByLogin(login);
        if(userOpt.isEmpty()) throw new RuntimeException("User not found");
        if (!userDetails.getAuthorities().toString().contains("ROLE_ADMIN")) {
            return null;
        }
        return userManagementService.getUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserInfo> get(@PathVariable String id, @AuthenticationPrincipal UserDetails userDetails){
        String login = userDetails.getUsername();
        Optional<User> userOpt = userManagementService.getUserByLogin(login);
        if(userOpt.isEmpty()) throw new RuntimeException("User not found");
        if (!userOpt.get().getId().equals(id) && !userDetails.getAuthorities().toString().contains("ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Optional<User> user = userManagementService.getUserById(id);
        if(user.isPresent()) return ResponseEntity.ok(user.get().toDTO());
        else return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Void> delete(@PathVariable String id, @AuthenticationPrincipal UserDetails userDetails){
        String login = userDetails.getUsername();
        Optional<User> userOpt = userManagementService.getUserByLogin(login);
        if(userOpt.isEmpty()) throw new RuntimeException("User not found");
        if (!userDetails.getAuthorities().toString().contains("ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        userManagementService.removeUser(id);
        return ResponseEntity.noContent().build();
    }
}
