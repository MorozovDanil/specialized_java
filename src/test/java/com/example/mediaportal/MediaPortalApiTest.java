package com.example.mediaportal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;


import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=${TEST_DATABASE_URL:jdbc:tc:postgresql:16-alpine:///media_portal}")
@AutoConfigureMockMvc
class MediaPortalApiTest {
    private static final String PODCASTS = "/api/podcasts";


    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    @ParameterizedTest(name = "{0}")
    @MethodSource("resources")
    void crudPersistsChangesAndDeletedResourcesReturn404(Resource resource) throws Exception {
        JsonNode id = create(resource.path(), resource.original());
        String item = resource.path() + "/" + id.asLong();
        ObjectNode original = withId(resource.original(), id);
        ObjectNode updated = withId(resource.updated(), id);

        assertThat(readJson(mvc.perform(get(item)).andExpect(status().isOk()).andReturn()))
                .isEqualTo(original);
        assertThat(list(resource.path())).contains(original);

        assertThat(readJson(mvc.perform(put(item).contentType(APPLICATION_JSON).content(resource.updated()))
                .andExpect(status().isOk()).andReturn())).isEqualTo(updated);
        assertThat(readJson(mvc.perform(get(item)).andExpect(status().isOk()).andReturn()))
                .isEqualTo(updated);
        assertThat(list(resource.path())).contains(updated);

        mvc.perform(delete(item)).andExpect(status().isNoContent()).andExpect(content().string(""));
        assertThat(list(resource.path())).noneMatch(entry -> entry.path("id").equals(id));
        expectError(mvc.perform(get(item)), HttpStatus.NOT_FOUND);
        expectError(mvc.perform(put(item).contentType(APPLICATION_JSON).content(resource.updated())),
                HttpStatus.NOT_FOUND);
        expectError(mvc.perform(delete(item)), HttpStatus.NOT_FOUND);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("resources")
    void validatesPostAndPutWithFieldErrors(Resource resource) throws Exception {
        expectValidationErrors(mvc.perform(post(resource.path()).contentType(APPLICATION_JSON)
                .content(resource.invalid())), resource.invalidFields());

        JsonNode id = create(resource.path(), resource.original());
        String item = resource.path() + "/" + id.asLong();
        expectValidationErrors(mvc.perform(put(item).contentType(APPLICATION_JSON)
                .content(resource.invalid())), resource.invalidFields());
        assertThat(readJson(mvc.perform(get(item)).andExpect(status().isOk()).andReturn()))
                .isEqualTo(withId(resource.original(), id));
        mvc.perform(delete(item)).andExpect(status().isNoContent());
    }

    @Test
    void duplicatePodcastEpisodeNumbersReturn400() throws Exception {
        String duplicateNumbers = """
                {"title":"Podcast","episodes":[
                  {"number":1,"title":"Opening","audioUrl":"https://example.com/open.mp3","duration":30},
                  {"number":1,"title":"Closing","audioUrl":"https://example.com/close.mp3","duration":45}
                ]}
                """;
        expectError(mvc.perform(post(PODCASTS).contentType(APPLICATION_JSON).content(duplicateNumbers)),
                HttpStatus.BAD_REQUEST)
                .andExpect(result -> assertThat(result.getResolvedException())
                        .isInstanceOf(IllegalArgumentException.class));
    }

    @Test
    void invalidJsonAndUnsupportedMediaTypeHaveConsistentErrors() throws Exception {
        String fractionalDuration = """
                {"title":"Video","url":"https://example.com/video.mp4","duration":3.5}
                """;
        expectError(mvc.perform(post("/api/videos").contentType(APPLICATION_JSON).content(fractionalDuration)),
                HttpStatus.BAD_REQUEST);
        expectError(mvc.perform(post("/api/videos").contentType("text/plain").content(fractionalDuration)),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    void swaggerUiAndOpenApiAreAvailable() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        ResultActions docs = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
        for (String path : resources().map(Resource::path).toList()) {
            docs.andExpect(jsonPath("$.paths['%s'].post.responses['201']", path).exists());
            docs.andExpect(jsonPath("$.paths['%s/{id}'].delete.responses['204']", path).exists());
        }
    }

    private JsonNode create(String path, String request) throws Exception {
        MvcResult result = mvc.perform(post(path).contentType(APPLICATION_JSON).content(request))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andReturn();
        JsonNode body = readJson(result);
        JsonNode id = body.path("id");
        assertThat(id.isIntegralNumber() && id.canConvertToLong()).as("numeric response id").isTrue();
        assertThat(body).isEqualTo(withId(request, id));
        assertThat(URI.create(result.getResponse().getHeader(HttpHeaders.LOCATION)).getPath())
                .isEqualTo(path + "/" + id.asLong());
        return id;
    }

    private Iterable<JsonNode> list(String path) throws Exception {
        return readJson(mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray()).andReturn());
    }

    private JsonNode readJson(MvcResult result) throws IOException {
        return json.readTree(result.getResponse().getContentAsByteArray());
    }

    private ObjectNode withId(String request, JsonNode id) throws IOException {
        ObjectNode body = (ObjectNode) json.readTree(request);
        body.set("id", id);
        return body;
    }

    private static ResultActions expectError(ResultActions response, HttpStatus expected) throws Exception {
        return response.andExpect(status().is(expected.value()))
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(expected.value()))
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.message").value(not(blankOrNullString())));
    }

    private static void expectValidationErrors(ResultActions response, List<String> fields) throws Exception {
        expectError(response, HttpStatus.BAD_REQUEST).andExpect(jsonPath("$.errors").isMap());
        for (String field : fields) {
            response.andExpect(jsonPath("$.errors['%s']", field).isNotEmpty());
        }
    }

    private static Stream<Resource> resources() {
        return Stream.of(
                new Resource("/api/articles", """
                        {"title":"Article","text":"Original text","author":"Ada","publicationDate":"2026-01-01"}
                        """, """
                        {"title":"Revised","text":"Updated text","author":"Grace","publicationDate":"2026-02-02"}
                        """, """
                        {"title":" ","text":"","author":"","publicationDate":null}
                        """, List.of("title", "text", "author", "publicationDate")),
                new Resource("/api/videos", """
                        {"title":"Video","url":"https://example.com/first.mp4","duration":60}
                        """, """
                        {"title":"New cut","url":"http://example.com/revised.mp4","duration":90}
                        """, """
                        {"title":"","url":"ftp://example.com/video.mp4","duration":0}
                        """, List.of("title", "url", "duration")),
                new Resource(PODCASTS, """
                        {"title":"Podcast","episodes":[
                          {"number":1,"title":"Opening","audioUrl":"https://example.com/open.mp3","duration":30},
                          {"number":2,"title":"Closing","audioUrl":"https://example.com/close.mp3","duration":45}
                        ]}
                        """, """
                        {"title":"Revised podcast","episodes":[
                          {"number":1,"title":"New opening","audioUrl":"http://example.com/new.mp3","duration":75}
                        ]}
                        """, """
                        {"title":"Podcast","episodes":[
                          {"number":0,"title":"","audioUrl":"ftp://example.com/audio.mp3","duration":0}
                        ]}
                        """, List.of("episodes[0].number", "episodes[0].title",
                        "episodes[0].audioUrl", "episodes[0].duration")));
    }

    private record Resource(String path, String original, String updated, String invalid,
                            List<String> invalidFields) {
        @Override
        public String toString() {
            return path;
        }
    }
}
