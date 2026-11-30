package com.example.mediaportal.article;

import com.example.mediaportal.common.NotFoundException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class ArticleService {
    private final ArticleRepository repository;

    ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    List<ArticleDto.Response> list() {
        return repository.findAll(Sort.by("id")).stream().map(ArticleService::toResponse).toList();
    }

    ArticleDto.Response get(long id) {
        return toResponse(find(id));
    }

    @Transactional
    ArticleDto.Response create(ArticleDto.Request request) {
        Article article = new Article();
        article.apply(request);
        return toResponse(repository.save(article));
    }

    @Transactional
    ArticleDto.Response update(long id, ArticleDto.Request request) {
        Article article = find(id);
        article.apply(request);
        return toResponse(article);
    }

    @Transactional
    void delete(long id) {
        repository.delete(find(id));
    }

    private Article find(long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Article " + id + " not found"));
    }

    private static ArticleDto.Response toResponse(Article article) {
        return new ArticleDto.Response(article.id, article.title, article.text, article.author, article.publicationDate);
    }
}
