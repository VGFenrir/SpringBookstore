package org.example.repositories.JPA;

import org.example.models.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BooksJpaRepo extends JpaRepository<Book,String> {
    List<Book> findByStockGreaterThan(int amount);
}
