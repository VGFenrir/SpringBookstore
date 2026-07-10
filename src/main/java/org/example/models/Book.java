package org.example.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.models.DTO.BookInfo;

@Getter
@Setter
@Entity
@Table(name = "Books")
@AllArgsConstructor
@NoArgsConstructor
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String name;
    private String author;
    private int year;
    private String ISBN;
    private int stock;
    private int price;

    public BookInfo toDTO() {
        return new BookInfo(
                this.id,
                this.name,
                this.author,
                this.year,
                this.ISBN,
                this.stock,
                this.price
        );
    }
}
