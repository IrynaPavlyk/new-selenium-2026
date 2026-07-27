package org.example2.mod15.homework;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
@DisplayName("EcoNews Comments CRUD (OkHttp)")
class EcoNewsCommentsCrudDemoTest {

    private static final String BASE_URL = "https://greencity.greencity.cx.ua";

    // NOTE: If token expires tests start failing with
    // Code 401, generate a new token and update variable TOKEN
    private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpcnVza2EubTJAZ21haWwuY29tIiwicm9sZSI6WyJST0xFX1VTRVIiXSwiZXhwIjoxNzg1MTUxNjUxLCJ1c2VySWQiOjI1MjksImlhdCI6MTc4NTE0NDQ1MX0.vQdVDlc0z1j3EdgvWxQsHOX9vf2g164TkaJ80aKEwxE";

    private static final MediaType JSON =
            MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    private Long ecoNewsId;

    @BeforeEach
    void setUpNews() throws IOException {
        ecoNewsId = createEcoNews();
        log.info("Created eco-news #{} to attach comments to", ecoNewsId);
    }

    @AfterEach
    void tearDownNews() throws IOException {
        if (ecoNewsId != null) {
            deleteEcoNews(ecoNewsId);
            log.info("Deleted eco-news #{} (and its comments)", ecoNewsId);
        }
    }

    @Test
    @DisplayName("Added comment appears in the active comments list")
    void addedCommentAppearsInList() throws IOException {
        Long commentId = addComment(ecoNewsId, "TEST OkHttp", 0L);

        List<CommentDto> comments = fetchActiveComments(ecoNewsId, 0, 20);

        assertTrue(
                comments.stream().anyMatch(c -> commentId.equals(c.id) && "TEST OkHttp".equals(c.text)),
                "Expected the newly added comment to appear in the active comments list"
        );
    }

    @Test
    @DisplayName("Updating a comment changes its text")
    void updateChangesText() throws IOException {
        Long commentId = addComment(ecoNewsId, "original text", 0L);
        log.info("Created comment with comment ID #{}", commentId);
        log.info("Original text of comment is: '" + "original text'");

        updateComment(commentId, "updated text");
        log.info("Text after update is: '" + "updated text'");

        CommentDto updated = fetchActiveComments(ecoNewsId, 0, 20).stream()
                .filter(c -> commentId.equals(c.id))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Updated comment not found in list"));

        assertTrue(updated.text.contains("updated text"), "Text should reflect the update, got: " + updated.text);
        assertEquals("EDITED", updated.status, "Status should switch to EDITED after an update");
    }

    @Test
    @DisplayName("Removing a comment from the eco-news")
    void deleteComment() throws IOException {
        Long commentId = addComment(ecoNewsId, "original text", 0L);
        log.info("Created comment with comment ID #{}", commentId);

        deleteCommentId(commentId);
        log.info("Deleted comment #{}", commentId);
        CommentDto removed = fetchCommentId(commentId).get(0);

        // NOTE for deleted comment: Response Code: 200, Response body contains "status": "DELETED"
        assertTrue(fetchStatusCode(commentId) == 200,
                "Comment should no longer be accessible after deletion, but its ID is stored in the Data Base");
        assertEquals("DELETED", removed.status, "Status should switch to DELETED after a deletion");

        commentId = null;
    }

    // ---------- Comment API helper calls ----------
    private List<CommentDto> fetchCommentId(long id) throws IOException {
        HttpUrl url = HttpUrl.parse(BASE_URL + "/eco-news/comments/" + id)
                .newBuilder()
                .build();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("READ COMMENT WITH ID (commentID={}) -> {}", id, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("READ COMMENT WITH ID failed. HTTP " + response.code() + ". Body: " + json);
            }
            return Collections.singletonList(gson.fromJson(json, CommentDto.class));
        }
    }

    private List<CommentDto> fetchActiveComments(long ecoNewsId, int page, int size) throws IOException {
        HttpUrl url = HttpUrl.parse(BASE_URL + "/eco-news/" + ecoNewsId + "/comments/active")
                .newBuilder()
                .addQueryParameter("page", String.valueOf(page))
                .addQueryParameter("size", String.valueOf(size))
                .build();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("READ ACTIVE COMMENTS (ecoNewsId={}) -> {}", ecoNewsId, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("READ ACTIVE COMMENTS failed. HTTP " + response.code() + ". Body: " + json);
            }

            CommentPageDto pageDto = gson.fromJson(json, CommentPageDto.class);
            return pageDto.page != null ? pageDto.page : List.of();
        }
    }

    private Long addComment(long ecoNewsId, String text, Long parentCommentId) throws IOException {
        AddCommentDto dto = new AddCommentDto();
        dto.text = text;
        dto.parentCommentId = parentCommentId;

        // Server expects multipart/form-data with a part named "request", not a raw JSON body.
        RequestBody body = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("request", null,
                        RequestBody.create(gson.toJson(dto), JSON))
                .build();

        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + ecoNewsId + "/comments")
                .post(body)
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("ADD COMMENT (ecoNewsId={}) -> {}", ecoNewsId, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("ADD COMMENT failed. HTTP " + response.code() + ". Body: " + json);
            }

            CommentDto created = gson.fromJson(json, CommentDto.class);

            if (created == null || created.id == null) {
                throw new IOException("ADD COMMENT response missing id. Body: " + json);
            }

            return created.id;
        }
    }

    private void updateComment(long commentId, String newText) throws IOException {
        // Body is a raw JSON string, e.g. "updated text" (not wrapped in an object).
        RequestBody body = RequestBody.create(gson.toJson(newText), JSON);

        HttpUrl url = HttpUrl.parse(BASE_URL + "/eco-news/comments")
                .newBuilder()
                .addQueryParameter("commentId", String.valueOf(commentId))
                .build();

        Request request = new Request.Builder()
                .url(url)
                .patch(body)
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("UPDATE COMMENT (#{}) -> {}", commentId, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("UPDATE COMMENT failed for id " + commentId + ". HTTP " + response.code()
                        + ". Body: " + json);
            }
        }
    }

    private void deleteCommentId(Long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/comments/" + id)
                .delete()
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("Teardown: DELETE comment (#{}) -> {}", id, response.code());
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("DELETE failed for id " + id + ". HTTP " + response.code()
                        + ". Response body: " + json);
            }
        }
    }


    // ---------- Eco-news setup/teardown (mirrors EcoNewsCrudDemoTest) ----------
    private Long createEcoNews() throws IOException {
        AddEcoNewsRequest dto = new AddEcoNewsRequest();
        dto.title = "News for comment testing";
        dto.text = "This news item exists only to attach comment tests to.";
        dto.tags = List.of("News");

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
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("Setup: create eco-news failed. HTTP " + response.code() + ". Body: " + json);
            }

            AddEcoNewsResponse created = gson.fromJson(json, AddEcoNewsResponse.class);

            if (created == null || created.id == null) {
                throw new IOException("Setup: create eco-news response missing id. Body: " + json);
            }

            return created.id;
        }
    }

    private void deleteEcoNews(long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + id)
                .delete()
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.debug("Teardown: DELETE eco-news (#{}) -> {}", id, response.code());
            // Best-effort cleanup; don't fail the test suite over teardown issues.
        }
    }

    private String readRequiredBody(Response response) throws IOException {
        ResponseBody body = response.body();

        if (body == null) {
            throw new IOException("Response body is null. HTTP status: " + response.code());
        }

        return body.string();
    }

    private int fetchStatusCode(long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/comments/" + id)
                .get()
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            return response.code();
        }
    }

    // =======================================================================
    // POJOs (match the real response shape returned by /comments/active)
    // =======================================================================

    static class CommentPageDto {
        List<CommentDto> page;
        long totalElements;
        int currentPage;
        int totalPages;
    }

    static class CommentDto {
        Long id;
        String createdDate;
        String modifiedDate;
        Author author;
        Long parentCommentId;
        String text;
        int replies;
        int likes;
        int dislikes;
        boolean currentUserLiked;
        boolean currentUserDisliked;
        String status; // e.g. "ORIGINAL", "EDITED"
        List<String> additionalImages;
    }

    static class Author {
        Long id;
        String name;
        String profilePicturePath;
    }

    static class AddCommentDto {
        String text;
        Long parentCommentId;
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
}