
package com.aduin.service;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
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

        String boundary = "----ADUINBoundary"
                + UUID.randomUUID().toString().replace("-", "");

        StringBuilder body = new StringBuilder();

        for (Map.Entry<String, String> field : fields.entrySet()) {

            body.append("--").append(boundary).append("\r\n");

            body.append("Content-Disposition: form-data; name=\"")
                .append(field.getKey())
                .append("\"\r\n");

            body.append("Content-Type: text/plain; charset=UTF-8\r\n");
            body.append("\r\n");

            body.append(field.getValue());
            body.append("\r\n");
        }

        body.append("--").append(boundary).append("--\r\n");

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + endpoint))
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json")
            .header(
                "Content-Type",
                "multipart/form-data; boundary=" + boundary
            )
            .POST(
                HttpRequest.BodyPublishers.ofString(
                    body.toString(),
                    StandardCharsets.UTF_8
                )
            )
            .build();

        return CLIENT.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );
    }

    // CLEAR PHP SESSION COOKIE
    public static void clearSession() {
        COOKIE_MANAGER.getCookieStore().removeAll();
    }
}
