package com.example.mediaportal.article;

import com.example.mediaportal.common.NotFoundException;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {
    private static final long ID = 42L;
    private static final ArticleDto.Request ORIGINAL = new ArticleDto.Request(
            "First article", "Original text", "Ada", LocalDate.of(2026, 1, 1));

    @Mock
    private ArticleRepository repository;
    private ArticleService service;

    @BeforeEach
    void setUp() {
        service = new ArticleService(repository);
    }

    @Test
    void createsAndReturnsTheSavedArticle() {
        ArticleDto.Response expected = responseFor(ORIGINAL);
        when(repository.save(any(Article.class))).thenAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.id = ID;
            assertEquals(expected, snapshot(article));
            return article;
        });

        assertEquals(expected, service.create(ORIGINAL));
        verify(repository).save(any(Article.class));
    }

    @Test
    void updatesAllFieldsOnTheExistingArticle() {
        Article article = new Article();
        article.id = ID;
        article.apply(ORIGINAL);
        when(repository.findById(ID)).thenReturn(Optional.of(article));
        // Permit either an explicit save or JPA dirty checking.
        lenient().when(repository.save(article)).thenReturn(article);
        ArticleDto.Request updated = new ArticleDto.Request(
                "New headline", "Revised text", "Grace", LocalDate.of(2026, 2, 2));

        assertEquals(responseFor(updated), service.update(ID, updated));
        assertEquals(responseFor(updated), snapshot(article));
    }

    @Test
    void rejectsReadingOrUpdatingAMissingArticle() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.get(ID));
        assertThrows(NotFoundException.class, () -> service.update(ID, ORIGINAL));
        verify(repository, never()).save(any(Article.class));
    }

    private static ArticleDto.Response responseFor(ArticleDto.Request request) {
        return new ArticleDto.Response(ID, request.title(), request.text(), request.author(),
                request.publicationDate());
    }

    private static ArticleDto.Response snapshot(Article article) {
        return new ArticleDto.Response(article.id, article.title, article.text, article.author,
                article.publicationDate);
    }
}
