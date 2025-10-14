package com.Doritech.Dahua;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpHeaders;
import java.util.List;
import java.util.Optional;

public class DahuaSessionExample {

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newBuilder().build();

        // Step 1: Login
        String loginUrl = "http://192.168.1.23:90/cgi-bin/api/login";
        String loginBody = """
        {
            "userName": "admin",
            "password": "admin@123"
        }
        """;

        HttpRequest loginRequest = HttpRequest.newBuilder()
                .uri(URI.create(loginUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginBody))
                .build();

        HttpResponse<String> loginResponse = client.send(loginRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Login response code: " + loginResponse.statusCode());
        System.out.println("Login body: " + loginResponse.body());

        // Extract session ID from Set-Cookie
        Optional<String> sessionCookie = loginResponse.headers().firstValue("Set-Cookie");

        if (sessionCookie.isEmpty()) {
            System.out.println("Login failed: No session cookie returned.");
            return;
        }

        System.out.println("Session Cookie: " + sessionCookie.get());

        // Step 2: Use session to call /getBoundTime
        String apiUrl = "http://192.168.1.23:90/cgi-bin/api/storage/getBoundTime";
        String jsonBody = """
        {
            "channelList": [1, 2, 3, 4, 5]
        }
        """;

        HttpRequest apiRequest = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("Cookie", sessionCookie.get())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> apiResponse = client.send(apiRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("API Response code: " + apiResponse.statusCode());
        System.out.println("API Response body: " + apiResponse.body());
    }
}
