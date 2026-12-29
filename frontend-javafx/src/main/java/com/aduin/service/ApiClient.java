
package com.aduin.service;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

public class ApiClient {

    private static final String BASE_URL =
        "http://localhost/ADUIN-ADUAN-INFORMASI-/api/";

    private static final CookieManager COOKIE_MANAGER =
        new CookieManager(null, CookiePolicy.ACCEPT_ALL);

    private static final HttpClient CLIENT =
        HttpClient.newBuilder()
            .cookieHandler(COOKIE_MANAGER)
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private ApiClient() {
    }

    // GET REQUEST
    public static HttpResponse<String> get(String endpoint)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + endpoint))
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json")
            .GET()
            .build();

        return CLIENT.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );
    }

    // POST JSON
    public static HttpResponse<String> post(
            String endpoint,
            String jsonBody
    ) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + endpoint))
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json")
            .header("Content-Type", "application/json; charset=UTF-8")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        return CLIENT.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );
    }

    // POST MULTIPART FORM DATA
    public static HttpResponse<String> postMultipart(
            String endpoint,
            Map<String, String> fields
    ) throws IOException, InterruptedException {
        return postMultipart(endpoint, fields, List.of());
    }

    // POST MULTIPART FORM DATA WITH FILES
    public static HttpResponse<String> postMultipart(
            String endpoint,
            Map<String, String> fields,
            List<Path> files
    ) throws IOException, InterruptedException {

        String boundary = "----ADUINBoundary"
                + UUID.randomUUID().toString().replace("-", "");

        ByteArrayOutputStream body = new ByteArrayOutputStream();

        for (Map.Entry<String, String> field : fields.entrySet()) {

            write(body, "--" + boundary + "\r\n");
            write(body, "Content-Disposition: form-data; name=\""
                    + field.getKey() + "\"\r\n");
            write(body, "Content-Type: text/plain; charset=UTF-8\r\n\r\n");
            write(body, field.getValue());
            write(body, "\r\n");
        }

        if (files.size() > 5) {
            throw new IllegalArgumentException("Maksimal 5 file per unggahan");
        }

        for (Path file : files) {
            if (!Files.isRegularFile(file)) {
                throw new IOException("File tidak ditemukan: " + file);
            }
            if (Files.size(file) > 5L * 1024 * 1024) {
                throw new IOException("Ukuran file maksimal 5 MB: " + file.getFileName());
            }

            String filename = file.getFileName().toString()
                    .replaceAll("[^A-Za-z0-9._-]", "_");
            String contentType = Files.probeContentType(file);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            write(body, "--" + boundary + "\r\n");
            write(body, "Content-Disposition: form-data; name=\"evidence[]\"; filename=\""
                    + filename + "\"\r\n");
            write(body, "Content-Type: " + contentType + "\r\n\r\n");
            body.write(Files.readAllBytes(file));
            write(body, "\r\n");
        }

        write(body, "--" + boundary + "--\r\n");

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + endpoint))
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json")
            .header(
                "Content-Type",
                "multipart/form-data; boundary=" + boundary
            )
            .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
            .build();

        return CLIENT.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );
    }

    private static void write(ByteArrayOutputStream output, String value)
            throws IOException {
        output.write(value.getBytes(StandardCharsets.UTF_8));
    }

    // CLEAR PHP SESSION COOKIE
    public static void clearSession() {
        COOKIE_MANAGER.getCookieStore().removeAll();
    }
}
