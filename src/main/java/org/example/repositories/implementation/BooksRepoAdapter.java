package org.example.repositories.implementation;

import lombok.RequiredArgsConstructor;
import org.example.models.Book;
import org.example.repositories.BooksRepo;
import org.example.repositories.JPA.BooksJpaRepo;
import org.example.repositories.JPA.RolesJpaRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BooksRepoAdapter implements BooksRepo {
    private final BooksJpaRepo delegate;

    @Override
    public List<Book> findAvailable() {
        return delegate.findByStockGreaterThan(0);
    }

    @Override
    public List<Book> findAll() {
        return delegate.findAll();
    }

    @Override
    public void save(Book book) {
        delegate.save(book);
    }

    @Override
    public Optional<Book> findById(String id) {
        return delegate.findById(id);
    }

    @Override
    public void remove(Book book) {
        delegate.delete(book);
    }

    @Override
    public List<Book> findAllById(List<String> ids) {
        return delegate.findAllById(ids);
    }
}
