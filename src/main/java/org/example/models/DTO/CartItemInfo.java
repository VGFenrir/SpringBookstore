package org.example.models.DTO;

import org.example.models.Book;
import org.example.models.Cart;
import org.example.models.CartItem;
import org.example.repositories.BooksRepo;
import org.example.services.BookManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

public record CartItemInfo(String id, String cartId, String bookId, int quantity) {
    public CartItem toCartItem(Cart cart, BookManagementService service) {
        String id = this.id;
        Optional<Book> bookOpt = service.getById(bookId);
        if(bookOpt.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such book found");
        return new CartItem(id,cart,bookOpt.get(),quantity);
    }

    public CartItem toCartItem(Cart cart, Book book){
        String id = this.id;
        return new CartItem(id,cart,book,quantity);
    }

    public CartItemInfo incrementQuantity(int quantity) {
        int num = this.quantity;
        num += quantity;
        return new CartItemInfo(this.id, this.cartId, this.bookId,num);
    }
}
