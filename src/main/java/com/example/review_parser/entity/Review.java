package com.example.review_parser.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String author;

    @Column(length = 2000)
    private String text;

    private Integer rating;

    private LocalDate date;

    public Review() {}

    public Review(String author, String text, Integer rating, LocalDate date) {
        this.author = author;
        this.text = text;
        this.rating = rating;
        this.date = date;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}