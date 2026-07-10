package org.example.controllers;


import lombok.RequiredArgsConstructor;
import org.example.models.Cart;
import org.example.models.DTO.*;
import org.example.models.Order;
import org.example.models.Payment;
import org.example.models.User;
import org.example.services.CartManagementService;
import org.example.services.OrderManagementService;
import org.example.services.UserManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final UserManagementService userManagementService;
    private final OrderManagementService orderManagementService;
    private final CartManagementService cartManagementService;

    private String getUserId(UserDetails userDetails){
        String login = userDetails.getUsername();
        Optional<User> userOpt = userManagementService.getUserByLogin(login);
        if(userOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        return userOpt.get().getId();
    }

    @GetMapping()
    public List<OrderInfo> get(@AuthenticationPrincipal UserDetails userDetails){
        String userId = getUserId(userDetails);
        return orderManagementService.getOrdersByUserId(userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/user/{userId}")
    public List<OrderInfo> getById(@AuthenticationPrincipal UserDetails userDetails, @PathVariable String userId){
        getUserId(userDetails);
        return orderManagementService.getOrdersByUserId(userId);
    }

    @GetMapping("/fromCart")
    public ResponseEntity<OrderInfo> fromCart(@AuthenticationPrincipal UserDetails userDetails){
        String userId = getUserId(userDetails);

        Optional<Cart> cartOpt = cartManagementService.getCartByUserId(userId);
        if(cartOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No cart associated with the user");

        Optional<Order> orderOpt = orderManagementService.createOrderFromCart(cartOpt.get());
        if(orderOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while creating an order");

        cartManagementService.clearCart(cartOpt.get().getId());
        return ResponseEntity.ok(orderOpt.get().toDTO());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/changeOrderStatus")
    public ResponseEntity<OrderInfo> changeOrderStatus(@AuthenticationPrincipal UserDetails userDetails, @RequestBody OrderStatusChangeRequest request){
        getUserId(userDetails);
        return ResponseEntity.ok(orderManagementService.updateOrderStatus(request.orderId(), request.status()));
    }

    @GetMapping("/checkout/{orderId}")
    public ResponseEntity<String> checkout(@AuthenticationPrincipal UserDetails userDetails, @PathVariable String orderId){
        String userId = getUserId(userDetails);
        Optional<Order> orderOpt = orderManagementService.getOrderById(orderId);
        if(orderOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        if(!orderOpt.get().getUser().getId().equals(userId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The order is not associated wit the user");
        return ResponseEntity.ok(orderManagementService.checkoutOrder(orderOpt.get(), userId));
    }
}
