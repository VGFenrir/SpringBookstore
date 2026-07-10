package org.example.controllers;

import lombok.RequiredArgsConstructor;
import org.example.models.Cart;
import org.example.models.DTO.*;
import org.example.models.User;
import org.example.services.CartManagementService;
import org.example.services.UserManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/cart")
@RequiredArgsConstructor
public class CartsController {
    private final UserManagementService userManagementService;
    private final CartManagementService cartManagementService;

    private String getUserId(UserDetails userDetails){
        String login = userDetails.getUsername();
        Optional<User> userOpt = userManagementService.getUserByLogin(login);
        if(userOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        return userOpt.get().getId();
    }

    @GetMapping()
    public List<CartItemInfo> get(@AuthenticationPrincipal UserDetails userDetails){
        String userId = getUserId(userDetails);
        Optional<Cart> cart = cartManagementService.getCartByUserId(userId);
        if(cart.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No cart associated with the user");
        return cartManagementService.getCartItems(cart.get().getId());
    }

    @PostMapping("/add")
    public ResponseEntity<CartItemInfo> add(@AuthenticationPrincipal UserDetails userDetails, @RequestBody CartItemRequest request){
        String login = userDetails.getUsername();
        Optional<User> userOpt = userManagementService.getUserByLogin(login);
        if(userOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        User user =  userOpt.get();

        Optional<Cart> cartOpt = cartManagementService.getCartByUserId(user.getId());
        Cart cart = cartOpt.orElseGet(() -> cartManagementService.createCart(user));
        CartItemInfo cartItemInfo = new CartItemInfo(null, cart.getId(), request.bookId(), request.quantity());

        return ResponseEntity.ok(cartManagementService.addToCart(cartItemInfo, cart).toDTO());
    }

    @PatchMapping("/updateQuantity/{cartItemId}")
    public ResponseEntity<CartItemInfo> update(@AuthenticationPrincipal UserDetails userDetails, @RequestBody CartItemRequest request, @PathVariable String cartItemId){
        String userId = getUserId(userDetails);

        Optional<Cart> cartOpt = cartManagementService.getCartByUserId(userId);
        if(cartOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No cart associated with the user");
        String cartId = cartOpt.get().getId();
        return ResponseEntity.ok(cartManagementService.updateCartItemQuantity(cartId ,new CartItemInfo(cartItemId, cartId, request.bookId(), request.quantity())).toDTO());

    }

    @DeleteMapping("/delete/{cartItemId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails userDetails, @PathVariable String cartItemId){
        String userId = getUserId(userDetails);

        Optional<Cart> cartOpt = cartManagementService.getCartByUserId(userId);
        if(cartOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No cart associated with the user");
        String cartId = cartOpt.get().getId();

        cartManagementService.removeFromCart(cartId, cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clear(@AuthenticationPrincipal UserDetails userDetails){
        String userId = getUserId(userDetails);

        Optional<Cart> cartOpt = cartManagementService.getCartByUserId(userId);
        if(cartOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No cart associated with the user");
        String cartId = cartOpt.get().getId();
        cartManagementService.clearCart(cartId);
        return ResponseEntity.noContent().build();
    }
}
