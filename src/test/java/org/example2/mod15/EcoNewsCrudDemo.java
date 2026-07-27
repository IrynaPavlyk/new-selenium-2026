package org.example2.mod15;

import com.google.gson.Gson;
import okhttp3.*;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class EcoNewsCrudDemo {

    private static final String BASE_URL = "https://greencity.greencity.cx.ua";
    private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpcnVza2EubTJAZ21haWwuY29tIiwicm9sZSI6WyJST0xFX1VTRVIiXSwiZXhwIjoxNzg1MTQ4NjE2LCJ1c2VySWQiOjI1MjksImlhdCI6MTc4NTE0MTQxNn0.I2Vd2NtunhovnYSZ8YPZRokuk2ukjAXixA8gaQou5h8"; // Замініть на дійсний токен

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    public static void main(String[] args) throws IOException {
        EcoNewsCrudDemo app = new EcoNewsCrudDemo();

        // READ — доступно завжди, без токена
        app.readAll(0, 5);
        long anyId = app.getFirstNewsId();
        app.readOne(anyId);

        // CREATE / UPDATE / DELETE — лише з валідним токеном
        Long createdId = app.create();
        app.readOne(createdId);
        app.update(createdId);
        app.delete(createdId);
    }

    // ---------- READ: список новин (пагінація) ----------
    public void readAll(int page, int size) throws IOException {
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
            System.out.println("READ ALL -> " + response.code());

            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("READ ALL failed. HTTP " + response.code() + ". Response body: " + json);
            }

            EcoNewsPageDto pageDto = gson.fromJson(json, EcoNewsPageDto.class);
            List<EcoNewsDto> news = pageDto.items();

            System.out.println("  Отримано " + news.size()
                    + " із " + pageDto.totalElements + " новин");

            news.forEach(n ->
                    System.out.println("    #" + n.id + "  " + n.title));
        }
    }

    // ---------- READ: одна новина за id ----------
    public void readOne(long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + id)
                .get()
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            System.out.println("READ ONE (#" + id + ") -> " + response.code());

            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("READ ONE failed for id " + id + ". HTTP " + response.code()
                        + ". Response body: " + json);
            }

            EcoNewsDto news = gson.fromJson(json, EcoNewsDto.class);
            System.out.println("    title: " + news.title
                    + " | likes: " + news.likes + " | tags: " + news.tags);
        }
    }

    // ---------- CREATE: додати новину (multipart + JSON-частина) ----------
    public long create() throws IOException {
        AddEcoNewsRequest dto = new AddEcoNewsRequest();
        dto.title = "OkHttp CRUD demo";
        dto.text = "Ця новина створена автотестом для демонстрації CRUD через OkHttp.";
        dto.tags = List.of("News");

        // Головна деталь: JSON іде окремою частиною з ім'ям, що збігається
        // з @RequestPart на бекенді — "addEcoNewsDtoRequest".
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
            System.out.println("\nCREATE -> " + response.code());

            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("CREATE failed. HTTP " + response.code() + ". Response body: " + json);
            }

            AddEcoNewsResponse created =
                    gson.fromJson(json, AddEcoNewsResponse.class);

            if (created == null || created.id == null) {
                throw new IOException("CREATE response does not contain created news id. Response body: " + json);
            }

            System.out.println("    Створено новину з id = " + created.id);
            return created.id;
        }
    }

    // ---------- UPDATE: оновити новину (PUT /eco-news/{id}) ----------
    public void update(Long id) throws IOException {
        UpdateEcoNewsDto dto = new UpdateEcoNewsDto();
        dto.id = id;
        dto.title = "OkHttp CRUD demo (updated)";
        dto.content = "Текст новини оновлено тим самим автотестом через PUT.";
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
            System.out.println("UPDATE (#" + id + ") -> " + response.code());

            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("UPDATE failed for id " + id + ". HTTP " + response.code()
                        + ". Response body: " + json);
            }
        }
    }

    // ---------- DELETE: видалити новину ----------
    public void delete(Long id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/eco-news/" + id)
                .delete()
                .addHeader("Authorization", "Bearer " + TOKEN)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            System.out.println("DELETE (#" + id + ") -> " + response.code());

            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("DELETE failed for id " + id + ". HTTP " + response.code()
                        + ". Response body: " + json);
            }
        }
    }

    // ---------- допоміжний: дістати будь-який існуючий id ----------
    private long getFirstNewsId() throws IOException {
        HttpUrl url = Objects.requireNonNull(HttpUrl.parse(BASE_URL + "/eco-news")).newBuilder()
                .addQueryParameter("page", "0")
                .addQueryParameter("size", "1")
                .build();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String json = readRequiredBody(response);

            if (!response.isSuccessful()) {
                throw new IOException("Failed to get first news id. HTTP " + response.code()
                        + ". Response body: " + json);
            }

            EcoNewsPageDto p = gson.fromJson(json, EcoNewsPageDto.class);
            List<EcoNewsDto> news = p.items();

            if (news.isEmpty()) {
                throw new IOException("No eco news found. Response body: " + json);
            }

            EcoNewsDto firstNews = news.getFirst();

            if (firstNews.id == null) {
                throw new IOException("First eco news does not contain id. Response body: " + json);
            }

            return firstNews.id;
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
    // POJO під запити/відповіді (спрощені; поля збігаються з ключами JSON)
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
        String creationDate;   // навмисно String (Gson не парсить ZonedDateTime "з коробки")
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