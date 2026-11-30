package com.example.mediaportal.podcast;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "podcast_episodes")
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "podcast_id", nullable = false)
    private Podcast podcast;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "audio_url", nullable = false, length = 2048)
    private String audioUrl;

    @Column(nullable = false)
    private int duration;

    protected Episode() {}

    Episode(Podcast podcast, int number, String title, String audioUrl, int duration) {
        this.podcast = podcast;
        this.number = number;
        this.title = title;
        this.audioUrl = audioUrl;
        this.duration = duration;
    }

    int getNumber() {
        return number;
    }

    String getTitle() {
        return title;
    }

    String getAudioUrl() {
        return audioUrl;
    }

    int getDuration() {
        return duration;
    }
}
