package com.example.mediaportal.article;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ArticleController.PATH)
class ArticleController {
    static final String PATH = "/api/articles";
    private final ArticleService service;

    ArticleController(ArticleService service) {
        this.service = service;
    }

    @GetMapping
    List<ArticleDto.Response> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    ArticleDto.Response get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<ArticleDto.Response> create(@Valid @RequestBody ArticleDto.Request request) {
        ArticleDto.Response article = service.create(request);
        return ResponseEntity.created(URI.create(PATH + "/" + article.id())).body(article);
    }

    @PutMapping("/{id}")
    ArticleDto.Response update(@PathVariable long id, @Valid @RequestBody ArticleDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
