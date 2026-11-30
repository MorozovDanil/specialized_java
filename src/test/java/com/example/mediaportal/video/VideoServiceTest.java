package com.example.mediaportal.video;

import com.example.mediaportal.common.NotFoundException;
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
class VideoServiceTest {
    private static final long ID = 42L;
    private static final VideoDto.Request ORIGINAL = new VideoDto.Request(
            "First video", "https://example.com/first.mp4", 60);

    @Mock
    private VideoRepository repository;
    private VideoService service;

    @BeforeEach
    void setUp() {
        service = new VideoService(repository);
    }

    @Test
    void createsAndReturnsTheSavedVideo() {
        VideoDto.Response expected = responseFor(ORIGINAL);
        when(repository.save(any(Video.class))).thenAnswer(invocation -> {
            Video video = invocation.getArgument(0);
            video.id = ID;
            assertEquals(expected, snapshot(video));
            return video;
        });

        assertEquals(expected, service.create(ORIGINAL));
        verify(repository).save(any(Video.class));
    }

    @Test
    void updatesAllFieldsOnTheExistingVideo() {
        Video video = new Video();
        video.id = ID;
        video.apply(ORIGINAL);
        when(repository.findById(ID)).thenReturn(Optional.of(video));
        // Permit either an explicit save or JPA dirty checking.
        lenient().when(repository.save(video)).thenReturn(video);
        VideoDto.Request updated = new VideoDto.Request(
                "New cut", "http://example.com/revised.mp4", 90);

        assertEquals(responseFor(updated), service.update(ID, updated));
        assertEquals(responseFor(updated), snapshot(video));
    }

    @Test
    void rejectsReadingOrUpdatingAMissingVideo() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.get(ID));
        assertThrows(NotFoundException.class, () -> service.update(ID, ORIGINAL));
        verify(repository, never()).save(any(Video.class));
    }

    private static VideoDto.Response responseFor(VideoDto.Request request) {
        return new VideoDto.Response(ID, request.title(), request.url(), request.duration());
    }

    private static VideoDto.Response snapshot(Video video) {
        return new VideoDto.Response(video.id, video.title, video.url, video.duration);
    }
}
