package com.example.mediaportal.video;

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
@RequestMapping(VideoController.PATH)
class VideoController {
    static final String PATH = "/api/videos";
    private final VideoService service;

    VideoController(VideoService service) {
        this.service = service;
    }

    @GetMapping
    List<VideoDto.Response> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    VideoDto.Response get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<VideoDto.Response> create(@Valid @RequestBody VideoDto.Request request) {
        VideoDto.Response video = service.create(request);
        return ResponseEntity.created(URI.create(PATH + "/" + video.id())).body(video);
    }

    @PutMapping("/{id}")
    VideoDto.Response update(@PathVariable long id, @Valid @RequestBody VideoDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
