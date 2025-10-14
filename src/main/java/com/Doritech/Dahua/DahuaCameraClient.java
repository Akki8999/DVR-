package com.Doritech.Dahua;

import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import org.json.JSONObject;

public class DahuaCameraClient {

    private final String baseUrl;
    private final String username;
    private final String password;
    private final HttpClient httpClient;

    public DahuaCameraClient(String baseUrl, String username, String password) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.username = username;
        this.password = password;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * 🔐 Login using Dahua RPC2_Login (works for most cameras)
     */
    public String loginAndGetSession() throws IOException, InterruptedException {
        String url = baseUrl + "/RPC2_Login";

        // Step 1: Send initial login request
        JSONObject loginRequest = new JSONObject();
        loginRequest.put("method", "global.login");
        JSONObject params = new JSONObject();
        params.put("userName", username);
        params.put("password", "");
        params.put("clientType", "JavaClient");
        loginRequest.put("params", params);
        loginRequest.put("id", 1);

        HttpRequest request1 = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginRequest.toString()))
                .build();

        HttpResponse<String> response1 = httpClient.send(request1, HttpResponse.BodyHandlers.ofString());
        if (response1.statusCode() != 200) {
            throw new IOException("Initial login request failed: " + response1.body());
        }

        JSONObject resp1 = new JSONObject(response1.body());
        if (!resp1.has("params")) {
            throw new IOException("Invalid first login response: " + response1.body());
        }

        // Step 2: Extract random and realm
        JSONObject paramsObj = resp1.getJSONObject("params");
        String random = paramsObj.getString("random");
        String realm = paramsObj.getString("realm");

        // Step 3: Generate password hash as per Dahua Digest Auth
        String hashedPwd = md5(username + ":" + realm + ":" + password);
        String loginPassword = md5(username + ":" + random + ":" + hashedPwd);

        // Step 4: Send login with hashed password
        JSONObject loginRequest2 = new JSONObject();
        loginRequest2.put("method", "global.login");
        JSONObject params2 = new JSONObject();
        params2.put("userName", username);
        params2.put("password", loginPassword);
        params2.put("clientType", "JavaClient");
        params2.put("authorityType", "Default");
        loginRequest2.put("params", params2);
        loginRequest2.put("id", 2);
        loginRequest2.put("session", resp1.getString("session"));

        HttpRequest request2 = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginRequest2.toString()))
                .build();

        HttpResponse<String> response2 = httpClient.send(request2, HttpResponse.BodyHandlers.ofString());
        if (response2.statusCode() != 200) {
            throw new IOException("Login failed: " + response2.body());
        }

        JSONObject resp2 = new JSONObject(response2.body());
        if (!resp2.has("session")) {
            throw new IOException("Login failed, session not found: " + response2.body());
        }

        String sessionId = resp2.getString("session");
        System.out.println("✅ Login successful, session: " + sessionId);
        return sessionId;
    }

    /**
     * 🎥 Fetch MJPEG Stream (3 frames demo)
     */
    public void getMJPEGStream(int channel, int subtype, String session) throws IOException, InterruptedException {
        String url = String.format("%s/cgi-bin/mjpg/video.cgi?channel=%d&subtype=%d&session=%s",
                baseUrl, channel, subtype, session);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "multipart/x-mixed-replace")
                .GET()
                .build();

        HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to get MJPEG stream: " + response.statusCode());
        }

        System.out.println("📹 Stream connected... reading frames");

        try (InputStream in = response.body()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            int frameCount = 0;

            File outputDir = new File("frames");
            if (!outputDir.exists()) outputDir.mkdirs();

            ByteArrayOutputStream imageBuffer = new ByteArrayOutputStream();

            while ((bytesRead = in.read(buffer)) != -1) {
                imageBuffer.write(buffer, 0, bytesRead);

                byte[] data = imageBuffer.toByteArray();
                int start = findMarker(data, new byte[]{(byte) 0xFF, (byte) 0xD8});
                int end = findMarker(data, new byte[]{(byte) 0xFF, (byte) 0xD9});

                if (start >= 0 && end > start) {
                    byte[] jpeg = new byte[end - start + 2];
                    System.arraycopy(data, start, jpeg, 0, jpeg.length);

                    File frameFile = new File(outputDir, "frame_" + (++frameCount) + ".jpg");
                    try (FileOutputStream fos = new FileOutputStream(frameFile)) {
                        fos.write(jpeg);
                    }
                    System.out.println("🖼 Saved frame: " + frameFile.getAbsolutePath());

                    imageBuffer.reset();

                    if (frameCount >= 3) break;
                }
            }
        }
    }

    private int findMarker(byte[] data, byte[] marker) {
        for (int i = 0; i < data.length - marker.length; i++) {
            boolean match = true;
            for (int j = 0; j < marker.length; j++) {
                if (data[i + j] != marker[j]) {
                    match = false;
                    break;
                }
            }
            if (match) return i;
        }
        return -1;
    }

    private static String md5(String s) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(s.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : array) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 🧪 Example usage
    public static void main(String[] args) {
        try {
            DahuaCameraClient client = new DahuaCameraClient("http://192.168.1.23", "admin", "admin@123");
            String session = client.loginAndGetSession();
            client.getMJPEGStream(1, 0, session);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
