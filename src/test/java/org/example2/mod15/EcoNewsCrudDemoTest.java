package org.example2.mod15;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Slf4j
@DisplayName("EcoNews CRUD (OkHttp)")
class EcoNewsCrudDemoTest {

    private static final String BASE_URL = "https://greencity.greencity.cx.ua";
    private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJvbHlhLnNodXRpbGV2YUBnbWFpbC5jb20iLCJyb2xlIjpbIlJPTEVfVVNFUiJdLCJleHAiOjE3ODM2NzQxNDcsInVzZXJJZCI6OCwiaWF0IjoxNzgzNjY2OTQ3fQ.oq9K1KL4susKlzrAh9JnxOWkyhoPz9VPWo_iOYyVi28"; // Replace with a valid token

    private static final MediaType JSON =
            MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    // ---------- READ: does not need a token, does not depend on the CRUD news item ----------
    @Nested
    @DisplayName("Reading news (no token)")
    class ReadOnly {

        @Test
        @DisplayName("GET /eco-news returns a page of news")
        void readAllReturnsNonEmptyPage() throws IOException {
            EcoNewsPageDto pageDto = fetchNewsPage(0, 5);

            assertFalse(pageDto.items().isEmpty(), "Expected at least one news item in the response");
            assertTrue(pageDto.totalElements > 0, "totalElements should be greater than zero");
        }

        @Test
        @DisplayName("GET /eco-news/{id} returns news details")
        void readOneReturnsDetails() throws IOException {
            long id = getFirstNewsId();

            EcoNewsDto news = fetchNewsById(id);

            assertNotNull(news.title, "News title should not be null");
        }
    }

    // ---------- CRUD: each test gets its own freshly created news item ----------
    @Nested
    @DisplayName("News CRUD operations (require a token)")
    class CrudOperations {

        private Long newsId;

        @BeforeEach
        void createFreshNews() throws IOException {
            assumeTrue(isTokenConfigured(), "Skipped: no valid JWT token configured");
            newsId = createNews();
            log.info("Created test news #{}", newsId);
        }

        @AfterEach
        void deleteIfStillExists() throws IOException {
            if (newsId != null) {
                log.info("Cleaning up test news #{}", newsId);
                deleteNews(newsId);
            }
        }

        @Test
        @DisplayName("Created news is readable")
        void createdNewsIsReadable() throws IOException {
            EcoNewsDto created = fetchNewsById(newsId);
            log.info("Read back news #{}: title='{}'", newsId, created.title);

            assertEquals("OkHttp CRUD demo", created.title, "Created news title should match");
        }

        @Test
        @DisplayName("Update changes the news title")
        void updateChangesTitle() throws IOException {
            updateNews(newsId);
            log.info("Updated news #{}", newsId);

            EcoNewsDto updated = fetchNewsById(newsId);

            assertEquals("OkHttp CRUD demo (updated)", updated.title, "Title should change after update");
        }

        @Test
        @DisplayName("Delete removes the news")
        void deleteRemovesNews() throws IOException {
            deleteNews(newsId);
            log.info("Deleted news #{}", newsId);

            assertTrue(fetchStatusCode(newsId) >= 400, "News should no longer be accessible after deletion");

            newsId = null; // already deleted, @AfterEach must not delete it again
        }
    }

    private boolean isTokenConfigured() {
        return !"your_valid_jwt_token_here".equals(TOKEN);
    }

    // ---------- API helper calls ----------
    private EcoNewsPageDto fetchNewsPage(int page, int size) throws IOException {
        HttpUrl url = Objects.requireNonNull(HttpUrl.parse(BASE_URL + "/eco-news")).newBuilder()
                .addQueryParameter("page", String.valueOf(page))
                .addQueryParameter("size", String.valueOf(size))
                .build();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("READ ALL (page={}, size={}) -> {}", page, size, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("READ ALL failed. HTTP " + response.code() + ". Response body: " + json);
            }

            return gson.fromJson(json, EcoNewsPageDto.class);
        }
    }

    private EcoNewsDto fetchNewsById(long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + id)
                .get()
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("READ ONE (#{}) -> {}", id, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("READ ONE failed for id " + id + ". HTTP " + response.code()
                        + ". Response body: " + json);
            }

            return gson.fromJson(json, EcoNewsDto.class);
        }
    }

    private int fetchStatusCode(long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + id)
                .get()
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            return response.code();
        }
    }

    private long getFirstNewsId() throws IOException {
        EcoNewsPageDto pageDto = fetchNewsPage(0, 1);
        List<EcoNewsDto> news = pageDto.items();

        if (news.isEmpty()) {
            throw new IOException("No eco news found");
        }

        EcoNewsDto firstNews = news.get(0);

        if (firstNews.id == null) {
            throw new IOException("First eco news does not contain id");
        }

        return firstNews.id;
    }

    private Long createNews() throws IOException {
        AddEcoNewsRequest dto = new AddEcoNewsRequest();
        dto.title = "OkHttp CRUD demo";
        dto.text = "This news item was created by an autotest to demonstrate CRUD via OkHttp.";
        dto.tags = List.of("News");

        // Key detail: the JSON is sent as a separate part whose name matches
        // the @RequestPart on the backend — "addEcoNewsDtoRequest".
        RequestBody body = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("addEcoNewsDtoRequest", null,
                        RequestBody.create(gson.toJson(dto), JSON))
                .build();

        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news")
                .post(body)
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("CREATE -> {}", response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("CREATE failed. HTTP " + response.code() + ". Response body: " + json);
            }

            AddEcoNewsResponse created = gson.fromJson(json, AddEcoNewsResponse.class);

            if (created == null || created.id == null) {
                throw new IOException("CREATE response does not contain created news id. Response body: " + json);
            }

            return created.id;
        }
    }

    private void updateNews(Long id) throws IOException {
        UpdateEcoNewsDto dto = new UpdateEcoNewsDto();
        dto.id = id;
        dto.title = "OkHttp CRUD demo (updated)";
        dto.content = "News content updated by the same autotest via PUT.";
        dto.tags = List.of("News");

        RequestBody body = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("updateEcoNewsDto", null,
                        RequestBody.create(gson.toJson(dto), JSON))
                .build();

        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + id)
                .put(body)
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("UPDATE (#{}) -> {}", id, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("UPDATE failed for id " + id + ". HTTP " + response.code()
                        + ". Response body: " + json);
            }
        }
    }

    private void deleteNews(Long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + id)
                .delete()
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("DELETE (#{}) -> {}", id, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("DELETE failed for id " + id + ". HTTP " + response.code()
                        + ". Response body: " + json);
            }
        }
    }

    private String readRequiredBody(Response response) throws IOException {
        ResponseBody body = response.body();

        if (body == null) {
            throw new IOException("Response body is null. HTTP status: " + response.code());
        }

        return body.string();
    }

    // =======================================================================
    // POJOs for requests/responses (simplified; fields match JSON keys)
    // =======================================================================

    static class EcoNewsPageDto {
        List<EcoNewsDto> page;
        List<EcoNewsDto> content;
        long totalElements;
        int currentPage;
        int totalPages;

        List<EcoNewsDto> items() {
            if (page != null) {
                return page;
            }

            if (content != null) {
                return content;
            }

            return Collections.emptyList();
        }
    }

    static class EcoNewsDto {
        Long id;
        String title;
        String content;
        String shortInfo;
        String imagePath;
        String creationDate;   // intentionally String (Gson does not parse ZonedDateTime out of the box)
        Author author;
        List<String> tags;
        int likes;
        int countComments;
    }

    static class Author {
        Long id;
        String name;
    }

    static class AddEcoNewsRequest {
        String title;
        String text;
        List<String> tags;
        String source;
        String shortInfo;
    }

    static class AddEcoNewsResponse {
        Long id;
        String title;
        String text;
        List<String> tags;
    }

    static class UpdateEcoNewsDto {
        Long id;
        String title;
        String content;
        String shortInfo;
        List<String> tags;
        String source;
    }
}