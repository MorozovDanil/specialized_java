package com.example.mediaportal.video;

import com.example.mediaportal.common.NotFoundException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class VideoService {
    private final VideoRepository repository;

    VideoService(VideoRepository repository) {
        this.repository = repository;
    }

    List<VideoDto.Response> list() {
        return repository.findAll(Sort.by("id")).stream().map(VideoService::toResponse).toList();
    }

    VideoDto.Response get(long id) {
        return toResponse(find(id));
    }

    @Transactional
    VideoDto.Response create(VideoDto.Request request) {
        Video video = new Video();
        video.apply(request);
        return toResponse(repository.save(video));
    }

    @Transactional
    VideoDto.Response update(long id, VideoDto.Request request) {
        Video video = find(id);
        video.apply(request);
        return toResponse(video);
    }

    @Transactional
    void delete(long id) {
        repository.delete(find(id));
    }

    private Video find(long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Video " + id + " not found"));
    }

    private static VideoDto.Response toResponse(Video video) {
        return new VideoDto.Response(video.id, video.title, video.url, video.duration);
    }
}
