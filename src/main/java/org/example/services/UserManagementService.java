package org.example.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.models.DTO.OrderInfo;
import org.example.models.DTO.UserInfo;
import org.example.models.Order;
import org.example.models.Role;
import org.example.models.User;
import org.example.repositories.BooksRepo;
import org.example.repositories.RolesRepo;
import org.example.repositories.OrdersRepo;
import org.example.repositories.UsersRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class UserManagementService {
    private final UsersRepo usersRepo;
    private final OrdersRepo ordersRepo;
    private final RolesRepo rolesRepo;
    private final PasswordEncoder passwordEncoder;

    public void register(UserInfo userInfo){
        if(userInfo.username() == null || userInfo.username().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Login cannot be empty");
        if(userInfo.password() == null ||userInfo.password().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password cannot be empty");
        if(usersRepo.findByUsername(userInfo.username()).isPresent()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"User already exists");

        Role userRole = rolesRepo.findByName("ROLE_USER").orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No ROLE_USER in database!"));
        User user = userInfo.toUser(passwordEncoder);
        user.setRoles(new HashSet<>(Set.of(userRole)));
        user.setDateOfJoining(LocalDateTime.now().toString());
        usersRepo.save(user);
    }

    public Optional<User> getUserByLogin(String login) {
        return usersRepo.findByUsername(login);
    }

    public Optional<User> getUserById(String id){
        return usersRepo.findById(id);
    }

    public List<User> getUsers() {
        return usersRepo.findAll();
    }

    public void removeUser(String id) {
        Optional<User> user = usersRepo.findById(id);
        if(user.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such user");

        if(!ordersRepo.findByUserIdAndPayment_Status(id, "pending").isEmpty())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User has pending payments");

        List<OrderInfo> orders = ordersRepo.findByUserIdAndStatusIn(id,List.of("pending", "paid", "sent", "packed"));
        if(!orders.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "User has unfinished deliveries");

        usersRepo.remove(user.get());
    }
}
