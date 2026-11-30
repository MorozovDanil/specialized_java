package com.example.mediaportal.video;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "videos")
class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String title;

    @Column(nullable = false, length = 2048)
    String url;

    @Column(nullable = false)
    Integer duration;

    protected Video() {}

    void apply(VideoDto.Request request) {
        title = request.title();
        url = request.url();
        duration = request.duration();
    }
}
