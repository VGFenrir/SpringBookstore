package org.example.controllers;

import lombok.RequiredArgsConstructor;
import org.example.JwtUtil;
import org.example.models.Book;
import org.example.models.DTO.BookChangeStockRequest;
import org.example.models.DTO.BookInfo;
import org.example.models.User;
import org.example.services.BookManagementService;
import org.example.services.UserManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.StreamingHttpOutputMessage;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/books")
@RequiredArgsConstructor
public class BooksController {
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserManagementService userManagementService;
    private final BookManagementService bookManagementService;

    private String getUserId(UserDetails userDetails){
        String login = userDetails.getUsername();
        Optional<User> userOpt = userManagementService.getUserByLogin(login);
        if(userOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        return userOpt.get().getId();
    }

    @GetMapping
    public List<Book> list(@RequestParam(name = "available", defaultValue = "false") boolean available, @AuthenticationPrincipal UserDetails userDetails) {
        String userId = getUserId(userDetails);
        return available ? bookManagementService.getAvailable()
                : bookManagementService.getAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<BookInfo> create(@RequestBody Book book, @AuthenticationPrincipal UserDetails userDetails) {
        String userId = getUserId(userDetails);
        if (!userDetails.getAuthorities().toString().contains("ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to user this endpoint");
        }
        return ResponseEntity.ok(bookManagementService.addBook(book).toDTO());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/changeStock")
    public ResponseEntity<String> changeStock(@RequestBody BookChangeStockRequest request, @AuthenticationPrincipal UserDetails userDetails){
        String userId = getUserId(userDetails);
        if (!userDetails.getAuthorities().toString().contains("ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to use this endpoint");
        }
        return ResponseEntity.ok(bookManagementService.setQuantity(request.bookId(), request.stock()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id, @AuthenticationPrincipal UserDetails userDetails) {
        String userId = getUserId(userDetails);
        if (!userDetails.getAuthorities().toString().contains("ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to use this endpoint");
        }
        bookManagementService.removeBook(id);
        return ResponseEntity.noContent().build();
    }
}
