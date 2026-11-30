package com.example.mediaportal.podcast;

import java.util.List;

public record PodcastResponse(Long id, String title, List<EpisodeResponse> episodes) {
    public record EpisodeResponse(int number, String title, String audioUrl, int duration) {}
}
