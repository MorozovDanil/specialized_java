package com.example.mediaportal.podcast;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record PodcastRequest(
        @NotBlank @Size(max = 255) String title,
        @NotNull List<@NotNull @Valid EpisodeRequest> episodes
) {
    public record EpisodeRequest(
            @NotNull @Positive Integer number,
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 2048) @URL
            @Pattern(regexp = "(?i)https?://[^\\s/?#]+\\S*", message = "must be an HTTP or HTTPS URL")
            String audioUrl,
            @NotNull @Positive Integer duration
    ) {}
}
