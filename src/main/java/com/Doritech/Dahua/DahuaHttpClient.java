package com.Doritech.Dahua;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

public class DahuaHttpClient {
    public static void main(String[] args) {
        try {
            String url = "http://192.168.1.23:90/cgi-bin/devVideoInput.cgi?action=getFocusStatus&channel=1";

            String username = "admin";
            String password = "admin@123";
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Basic " + encodedAuth)
                    .header("User-Agent", "client/1.0") // sometimes required by Dahua devices
                    .GET()
                    .build();

            System.out.println("Sending request...");

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Status Code: " + response.statusCode());
            System.out.println("Response Body:\n" + response.body());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
