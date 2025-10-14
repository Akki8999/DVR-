package com.Doritech.Dahua;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;

public class NetworkConnectionTest {

    public static void main(String[] args) {
            String apiUrl = "http://122.166.209.35:90/cgi-bin/api/tcpConnect/tcpTest";
        String ip = "10.34.9.21"; // The IP address of the HTTP server you want to test
        int port = 80; // The port number of the HTTP server (typically 80 for HTTP)

        // Authentication details
        String username = "admin";
        String password = "admin@123";

        // Creating the JSON request body
        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("Ip", ip);
        jsonPayload.put("Port", port);

        // Print the JSON request body for debugging
        System.out.println("Request Body: " + jsonPayload.toString());

        try {
            BasicCredentialsProvider credsProvider = new BasicCredentialsProvider();
            credsProvider.setCredentials(
                    new AuthScope("122.166.209.35", 90),
                    new UsernamePasswordCredentials(username, password)
            );

            try (CloseableHttpClient httpClient = HttpClients.custom()
                    .setDefaultCredentialsProvider(credsProvider)
                    .build()) {

                HttpPost request = new HttpPost(apiUrl);
                request.setHeader("Content-Type", "application/json");

                // Set the request body
                request.setEntity(new StringEntity(jsonPayload.toString()));

                // Print request for debugging
                System.out.println("Sending request: " + request.getRequestLine());

                try (CloseableHttpResponse response = httpClient.execute(request)) {
                    int statusCode = response.getStatusLine().getStatusCode();
                    String responseBody = EntityUtils.toString(response.getEntity());

                    System.out.println("Status Code: " + statusCode);
                    System.out.println("Response Body: " + responseBody);

                    // Check for success (status code 200)
                    if (statusCode == 200) {
                        // Parse and handle the response if needed
                        System.out.println("Connection test successful.");
                    } else if (statusCode == 400) {
                        System.out.println("Bad Request - Please check the API endpoint or parameters.");
                    } else {
                        System.out.println("Connection test failed.");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
