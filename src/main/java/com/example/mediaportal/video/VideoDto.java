package com.example.mediaportal.video;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public final class VideoDto {
    private VideoDto() {}

    public record Request(
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 2048) @URL
            @Pattern(regexp = "(?i)https?://[^\\s/?#]+\\S*", message = "must be an HTTP or HTTPS URL")
            String url,
            @NotNull @Positive Integer duration
    ) {}

    public record Response(Long id, String title, String url, Integer duration) {}
}
