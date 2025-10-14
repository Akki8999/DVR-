package com.Doritech.Dahua;

import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class DahuaTokenMjpegTest {

    private static final String CAMERA_URL = "http://192.168.1.23/cgi-bin/mjpg/video.cgi?channel=1&subtype=0";
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin@123";

    public static void main(String[] args) {
        // ✅ Credentials for Digest Auth
        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                AuthScope.ANY,
                new UsernamePasswordCredentials(USERNAME, PASSWORD)
        );

        // ✅ Create HTTP client with credentials
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .build()) {

            HttpGet request = new HttpGet(CAMERA_URL);

            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getStatusLine().getStatusCode();
                System.out.println("HTTP " + statusCode);

                if (statusCode == 200) {
                    System.out.println("✅ Connected to Dahua MJPEG stream.");

                    InputStream inputStream = response.getEntity().getContent();

                    // Save first frame for test
                    try (FileOutputStream fos = new FileOutputStream("frame.jpg")) {
                        byte[] buffer = new byte[4096];
                        int bytesRead = inputStream.read(buffer);
                        if (bytesRead > 0) {
                            fos.write(buffer, 0, bytesRead);
                            System.out.println("🖼️ Frame saved as frame.jpg");
                        }
                    }

                } else {
                    System.out.println("❌ Failed to get stream. Status: " + statusCode);
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
