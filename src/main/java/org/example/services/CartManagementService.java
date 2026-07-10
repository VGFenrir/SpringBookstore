package org.example.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.models.Book;
import org.example.models.Cart;
import org.example.models.CartItem;
import org.example.models.DTO.CartItemInfo;
import org.example.models.User;
import org.example.repositories.CartItemsRepo;
import org.example.repositories.CartRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class CartManagementService {
    private final CartRepo cartRepo;
    private final CartItemsRepo cartItemsRepo;
    private final BookManagementService bookManagementService;

    public Optional<Cart> getCartByUserId(String userId) {
        return cartRepo.findByUserId(userId);
    }

    public Cart createCart(User user) {
        return cartRepo.createCart(new Cart(null, user));
    }

    public CartItem addToCart(CartItemInfo cartItemInfo, Cart cart) {
        if(cartItemInfo.quantity() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantity below zero");
        Optional<CartItem> cartItemDbObjectOpt = cartItemsRepo.findByCartIdAndBookId(cart.getId(), cartItemInfo.bookId());
        if(cartItemDbObjectOpt.isPresent()){
            int quantity = cartItemInfo.quantity();
            return this.updateCartItemQuantity(cart.getId(),cartItemDbObjectOpt.get().toDTO().incrementQuantity(quantity));
        }
        Book book = validateCartItemQuantity(cartItemInfo);
        CartItem cartItem = cartItemInfo.toCartItem(cart,book);
        return cartItemsRepo.addToCart(cartItem);
    }

    public void removeFromCart(String cartId, String cartItemId) {
        CartItem cartItem = validateCart(cartId, cartItemId);
        cartItemsRepo.remove(cartItem);
    }

    public void clearCart(String cartId) {
        cartItemsRepo.clearCart(cartId);
    }

    public List<CartItemInfo> getCartItems(String cartId) {
        return cartItemsRepo.findByCartId(cartId);
    }

    public CartItem updateCartItemQuantity(String cartId, CartItemInfo cartItemInfo) {
        validateCart(cartId, cartItemInfo.id());
        validateCartItemQuantity(cartItemInfo);

        return cartItemsRepo.updateQuantity(cartItemInfo.id(), cartItemInfo.quantity());
    }

    private CartItem validateCart(String cartId, String cartItemId){
        Optional<CartItem> cartItemOpt = cartItemsRepo.findById(cartItemId);
        if(cartItemOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found");
        Cart itemCart = cartItemOpt.get().getCart();
        if(!itemCart.getId().equals(cartId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cart mismatch");
        return cartItemOpt.get();
    }

    private Book validateCartItemQuantity(CartItemInfo cartItemInfo){
        Optional<Book> book = bookManagementService.getById(cartItemInfo.bookId());
        if(book.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No book found");
        if(cartItemInfo.quantity() > book.get().getStock()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough books in stock");
        return book.get();
    }
}
