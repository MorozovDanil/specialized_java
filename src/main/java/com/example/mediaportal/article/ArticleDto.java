package com.example.mediaportal.article;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class ArticleDto {
    private ArticleDto() {}

    public record Request(
            @NotBlank @Size(max = 255) String title,
            @NotBlank String text,
            @NotBlank @Size(max = 255) String author,
            @NotNull LocalDate publicationDate
    ) {}

    public record Response(Long id, String title, String text, String author, LocalDate publicationDate) {}
}
