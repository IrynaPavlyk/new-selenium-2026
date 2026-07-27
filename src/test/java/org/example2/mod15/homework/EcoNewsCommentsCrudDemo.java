package org.example2.mod15.homework;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Slf4j
public class EcoNewsCommentsCrudDemo {

    private static final String BASE_URL = "https://greencity.greencity.cx.ua";

    // NOTE: JWT tokens expire (see the "exp" claim). If requests start failing with
    // 401, generate a fresh token and update GREEN CITY TOKEN
    private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpcnVza2EubTJAZ21haWwuY29tIiwicm9sZSI6WyJST0xFX1VTRVIiXSwiZXhwIjoxNzg1MTUxNjUxLCJ1c2VySWQiOjI1MjksImlhdCI6MTc4NTE0NDQ1MX0.vQdVDlc0z1j3EdgvWxQsHOX9vf2g164TkaJ80aKEwxE";

    private static final MediaType JSON =
            MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    public static void main(String[] args) throws IOException {
        EcoNewsCommentsCrudDemo app = new EcoNewsCommentsCrudDemo();

        Long ecoNewsId = app.createEcoNews();
        log.info("Created eco-news #" + ecoNewsId);

        //CREATE
        Long commentId = app.addComment(ecoNewsId, "TEST OkHttp", 0L);
        log.info("Created comment #" + commentId);

        //READ All comments per one Eco-News
        app.fetchActiveComments(ecoNewsId, 0, 5);

        //READ 1 comment by ID
        app.fetchCommentId(commentId);

        // UPDATE
        app.updateComment(commentId, "updated text");
        log.info("Updated comment #" + commentId);

        //DELETE
        app.deleteCommentId(commentId);
        log.info("Deleted comment with ID #{}", commentId);

        app.deleteEcoNews(ecoNewsId);
        log.info("Deleted eco-news #" + ecoNewsId);
    }

    // ---------- READ: список активних коментарів до новини ----------
    public List<CommentDto> fetchActiveComments(long ecoNewsId, int page, int size) throws IOException {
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
            log.info("READ ACTIVE COMMENTS (ecoNewsId=" + ecoNewsId + ") -> " + response.code());

            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("READ ACTIVE COMMENTS failed. HTTP " + response.code() + ". Body: " + json);
            }

            EcoNewsCommentsCrudDemo.CommentPageDto pageDto = gson.fromJson(json, EcoNewsCommentsCrudDemo.CommentPageDto.class);
            List<EcoNewsCommentsCrudDemo.CommentDto> comments = pageDto.items();

            System.out.println("  Отримано " + comments.size()
                    + " із " + pageDto.totalElements + " коментарів");

            comments.forEach(n ->
                    System.out.println("    #" + n.id + "  " + n.text));
            return pageDto.page != null ? pageDto.page : List.of();
        }
    }

    private CommentDto fetchCommentId(long id) throws IOException {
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

            CommentDto comment = gson.fromJson(json, CommentDto.class);
            System.out.println(comment);
            return comment;
        }
    }

    // ---------- CREATE: додати коментар ----------
    public Long addComment(long ecoNewsId, String text, Long parentCommentId) throws IOException {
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
            log.info("ADD COMMENT (ecoNewsId=" + ecoNewsId + ") -> " + response.code());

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

    // ---------- UPDATE: оновити текст коментаря (PATCH /eco-news/comments?commentId=) ----------
    public void updateComment(long commentId, String newText) throws IOException {
        // Тіло — це просто "сирий" JSON-рядок, напр. "updated text" (без обгортки в об'єкт).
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
            log.info("UPDATE COMMENT (#" + commentId + ") -> " + response.code());

            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("UPDATE COMMENT failed for id " + commentId + ". HTTP " + response.code()
                        + ". Body: " + json);
            }
        }
    }

    // ---------- REMOVE/DELETE comment: видаляє коментар --------------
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

    // ---------- допоміжний: створити eco-news, до якої будуть кріпитись коментарі ----------
    public Long createEcoNews() throws IOException {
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
                throw new IOException("Create eco-news failed. HTTP " + response.code() + ". Body: " + json);
            }

            AddEcoNewsResponse created = gson.fromJson(json, AddEcoNewsResponse.class);

            if (created == null || created.id == null) {
                throw new IOException("Create eco-news response missing id. Body: " + json);
            }

            return created.id;
        }
    }

    // ---------- допоміжний: видалити eco-news (і разом з нею її коментарі) ----------
    public void deleteEcoNews(long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + id)
                .delete()
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            log.info("DELETE eco-news (#" + id + ") -> " + response.code());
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
    // POJO під запити/відповіді
    // =======================================================================

    static class CommentPageDto {
        List<CommentDto> page;
        long totalElements;
        int currentPage;
        int totalPages;
        List<EcoNewsCommentsCrudDemo.CommentDto> items() {
            if (page != null) {
                return page;
            }

            return Collections.emptyList();
        }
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
        String status; // напр. "ORIGINAL", "EDITED"
        List<String> additionalImages;

        @Override
        public String toString() {
            return "CommentDto{id=" + id + ", text='" + text + "', status='" + status + "'}";
        }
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