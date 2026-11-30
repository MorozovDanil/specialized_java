package com.example.mediaportal.article;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "articles")
class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String title;

    @Column(nullable = false, columnDefinition = "text")
    String text;

    @Column(nullable = false)
    String author;

    @Column(nullable = false)
    LocalDate publicationDate;

    protected Article() {}

    void apply(ArticleDto.Request request) {
        title = request.title();
        text = request.text();
        author = request.author();
        publicationDate = request.publicationDate();
    }
}
