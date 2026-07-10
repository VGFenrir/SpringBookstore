package org.example.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.models.Book;
import org.example.repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class BookManagementService {

    private final BooksRepo booksRepo;
    private final OrderItemsRepo orderItemsRepo;
    private final CartItemsRepo cartItemsRepo;

    public List<Book> getAvailable() {
        return booksRepo.findAvailable();
    }

    public List<Book> getAll() {
        return booksRepo.findAll();
    }

    public Book addBook(Book book) {
        validate(book);
        booksRepo.save(book);
        return book;
    }

    public void removeBook(String id) {
        Optional<Book> book = booksRepo.findById(id);
        if(book.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No such book");
        if(orderItemsRepo.existsByBookId(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "This book is assigned to an order");
        if(cartItemsRepo.existsByBookId(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "This book is assigned to an active cart");

        booksRepo.remove(book.get());
    }

    public Optional<Book> getById(String bookId) {
        return booksRepo.findById(bookId);
    }

    public List<Book> getAllById(List<String> ids) {
        return booksRepo.findAllById(ids);
    }

    private void validate(Book book){
        if(book.getName() == null || book.getName().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No name given");
        if(book.getAuthor() == null || book.getAuthor().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No author given");
        if(book.getISBN() == null || book.getISBN().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No ISBN given");
        if(book.getStock() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bad stock data");
        if(book.getPrice() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bad price data");
    }

    public String setQuantity(String bookId, int stock) {
        Optional<Book> book = booksRepo.findById(bookId);
        if(book.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No such book");
        if(stock < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock is below zero");
        book.get().setStock(stock);
        booksRepo.save(book.get());
        return "Quantity updated.";
    }
}
