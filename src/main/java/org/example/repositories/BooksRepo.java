package org.example.repositories;

import org.example.models.Book;

import java.util.List;
import java.util.Optional;

public interface BooksRepo {
    List<Book> findAvailable();

    List<Book> findAll();

    void save(Book book);

    Optional<Book> findById(String id);

    void remove(Book book);

    List<Book> findAllById(List<String> ids);
}
