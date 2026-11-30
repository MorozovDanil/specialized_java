package com.example.mediaportal.podcast;

import com.example.mediaportal.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class PodcastService {
    private final PodcastRepository repository;

    public PodcastService(PodcastRepository repository) {
        this.repository = repository;
    }

    public List<PodcastResponse> findAll() {
        return repository.findAll().stream().map(PodcastService::toResponse).toList();
    }

    public PodcastResponse findById(Long id) {
        return toResponse(requirePodcast(id));
    }

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        Podcast podcast = new Podcast(request.title());
        replaceEpisodes(podcast, request.episodes());
        return toResponse(repository.save(podcast));
    }

    @Transactional
    public PodcastResponse update(Long id, PodcastRequest request) {
        Podcast podcast = requirePodcast(id);
        replaceEpisodes(podcast, request.episodes());
        podcast.rename(request.title());
        return toResponse(podcast);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(requirePodcast(id));
    }

    private Podcast requirePodcast(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Podcast not found: " + id));
    }

    private static void replaceEpisodes(Podcast podcast, List<PodcastRequest.EpisodeRequest> episodes) {
        Set<Integer> numbers = new HashSet<>();
        for (var episode : episodes) {
            if (!numbers.add(episode.number())) {
                throw new IllegalArgumentException("Duplicate episode number: " + episode.number());
            }
        }

        podcast.replaceEpisodes(episodes.stream()
                .sorted(Comparator.comparingInt(PodcastRequest.EpisodeRequest::number))
                .map(episode -> new Episode(podcast, episode.number(), episode.title(),
                        episode.audioUrl(), episode.duration()))
                .toList());
    }

    private static PodcastResponse toResponse(Podcast podcast) {
        var episodes = podcast.getEpisodes().stream()
                .map(episode -> new PodcastResponse.EpisodeResponse(episode.getNumber(),
                        episode.getTitle(), episode.getAudioUrl(), episode.getDuration()))
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}
