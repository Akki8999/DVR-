package com.Doritech.Dahua.Controller;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@RestController
public class DahuaLiveController {

    private static final Logger logger = LoggerFactory.getLogger(DahuaLiveController.class);

    // Camera configuration - UPDATE THESE FOR YOUR CAMERA
    private static final String CAMERA_IP = "192.168.1.23";
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin@123";

    // Common Dahua stream URLs - try these in order:
    private static final String[] CAMERA_URLS = {
            "http://" + CAMERA_IP + "/cgi-bin/mjpg/video.cgi?channel=1&subtype=0",  // MJPEG stream
            "http://" + CAMERA_IP + "/cgi-bin/snapshot.cgi?channel=1",              // Single snapshot
            "http://" + CAMERA_IP + "/cgi-bin/guest/Video.cgi?media=JPEG",          // Guest stream
            "http://" + CAMERA_IP + "/cgi-bin/video.cgi?channel=1&subtype=0",       // Alternative video
            "http://" + CAMERA_IP + "/cgi-bin/encoder?CH=1&STREAM=0"                // Encoder stream
    };

    private static final String PRIMARY_CAMERA_URL = CAMERA_URLS[0];

    // Create HTTP client with timeouts
    private CloseableHttpClient createHttpClient() {
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(10000) // 10 seconds
                .setSocketTimeout(30000)  // 30 seconds
                .setConnectionRequestTimeout(5000)
                .build();

        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(USERNAME, PASSWORD));

        return HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .setDefaultRequestConfig(requestConfig)
                .setConnectionTimeToLive(30, TimeUnit.SECONDS)
                .build();
    }

    @GetMapping("/test-connection")
    public String testConnection() {
        logger.info("Testing camera connection to: {}", CAMERA_IP);

        StringBuilder result = new StringBuilder("Camera Connection Test Results:\n\n");

        for (int i = 0; i < CAMERA_URLS.length; i++) {
            String url = CAMERA_URLS[i];
            result.append("URL ").append(i + 1).append(": ").append(url).append("\n");

            try (CloseableHttpClient httpClient = createHttpClient()) {
                HttpGet request = new HttpGet(url);

                try (CloseableHttpResponse response = httpClient.execute(request)) {
                    int statusCode = response.getStatusLine().getStatusCode();
                    String contentType = "N/A";
                    if (response.getEntity().getContentType() != null) {
                        contentType = response.getEntity().getContentType().getValue();
                    }

                    result.append("Status: ").append(statusCode)
                            .append(" | Content-Type: ").append(contentType)
                            .append(" | ").append(statusCode == 200 ? "SUCCESS" : "FAILED")
                            .append("\n\n");

                    logger.info("URL {} - Status: {}, Content-Type: {}", url, statusCode, contentType);

                } catch (IOException e) {
                    result.append("Status: ERROR - ").append(e.getMessage()).append("\n\n");
                    logger.error("Error testing URL {}: {}", url, e.getMessage());
                }

            } catch (Exception e) {
                result.append("Status: CLIENT ERROR - ").append(e.getMessage()).append("\n\n");
                logger.error("Error creating client for URL {}: {}", url, e.getMessage());
            }
        }

        return result.toString();
    }

    @GetMapping("/snapshot")
    public void getSnapshot(HttpServletResponse response) {
        logger.info("Capturing single snapshot from: {}", PRIMARY_CAMERA_URL);

        response.setContentType("image/jpeg");
        response.setHeader("Cache-Control", "no-cache");

        try (CloseableHttpClient httpClient = createHttpClient()) {
            HttpGet request = new HttpGet(PRIMARY_CAMERA_URL);

            try (CloseableHttpResponse camResponse = httpClient.execute(request);
                 InputStream in = camResponse.getEntity().getContent();
                 OutputStream out = response.getOutputStream()) {

                if (camResponse.getStatusLine().getStatusCode() != 200) {
                    logger.error("Camera returned status: {}", camResponse.getStatusLine().getStatusCode());
                    response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                    out.write(("Camera unavailable - Status: " + camResponse.getStatusLine().getStatusCode()).getBytes());
                    return;
                }

                // Read first complete JPEG frame
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] readBuffer = new byte[4096];
                int bytesRead;
                boolean foundStart = false;
                boolean foundEnd = false;
                int totalBytes = 0;

                while (!foundEnd && (bytesRead = in.read(readBuffer)) != -1) {
                    buffer.write(readBuffer, 0, bytesRead);
                    totalBytes += bytesRead;

                    byte[] currentData = buffer.toByteArray();

                    // Look for JPEG start marker (FF D8)
                    if (!foundStart && currentData.length >= 2) {
                        for (int i = 0; i < currentData.length - 1; i++) {
                            if ((currentData[i] & 0xFF) == 0xFF && (currentData[i + 1] & 0xFF) == 0xD8) {
                                foundStart = true;
                                logger.debug("Found JPEG start at position {}", i);
                                break;
                            }
                        }
                    }

                    // Look for JPEG end marker (FF D9)
                    if (foundStart && currentData.length >= 2) {
                        for (int i = 0; i < currentData.length - 1; i++) {
                            if ((currentData[i] & 0xFF) == 0xFF && (currentData[i + 1] & 0xFF) == 0xD9) {
                                foundEnd = true;
                                logger.debug("Found JPEG end at position {}", i);

                                // Extract the complete JPEG
                                byte[] jpegData = new byte[i + 2];
                                System.arraycopy(currentData, 0, jpegData, 0, i + 2);

                                out.write(jpegData);
                                logger.info("Snapshot captured successfully: {} bytes", jpegData.length);
                                return;
                            }
                        }
                    }

                    // Safety limit - don't read more than 1MB
                    if (totalBytes > 1024 * 1024) {
                        logger.warn("Reached safety limit without finding complete JPEG");
                        break;
                    }
                }

                // If we get here, we didn't find a complete JPEG
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.write("Could not capture complete JPEG frame".getBytes());
                logger.error("Failed to capture complete JPEG frame after {} bytes", totalBytes);

            }

        } catch (Exception e) {
            logger.error("Error capturing snapshot", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try {
                response.getWriter().write("Error: " + e.getMessage());
            } catch (IOException ex) {
                logger.error("Failed to send error response", ex);
            }
        }
    }

    @GetMapping("/live")
    public void streamLive(HttpServletResponse response) {
        logger.info("Starting live stream from: {}", PRIMARY_CAMERA_URL);

        // Set response headers for stream
        response.setContentType("multipart/x-mixed-replace; boundary=frame");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "close");
        response.setHeader("Pragma", "no-cache");

        try (CloseableHttpClient httpClient = createHttpClient()) {
            HttpGet request = new HttpGet(PRIMARY_CAMERA_URL);

            try (CloseableHttpResponse camResponse = httpClient.execute(request);
                 InputStream in = camResponse.getEntity().getContent();
                 OutputStream out = response.getOutputStream()) {

                if (camResponse.getStatusLine().getStatusCode() != 200) {
                    logger.error("Camera returned status: {}", camResponse.getStatusLine().getStatusCode());
                    response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                    out.write(("Camera unavailable - Status: " + camResponse.getStatusLine().getStatusCode()).getBytes());
                    return;
                }

                logger.info("Live stream started successfully. Content-Type: {}",
                        camResponse.getEntity().getContentType().getValue());

                // Simple stream forwarding
                byte[] buffer = new byte[8192];
                int bytesRead;
                int totalBytes = 0;
                long startTime = System.currentTimeMillis();

                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                    out.flush();
                    totalBytes += bytesRead;

                    // Check if client disconnected
                    if (response.getOutputStream()==null) {
                        logger.info("Client disconnected");
                        break;
                    }

                    // Log progress every 5 seconds
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - startTime > 5000) {
                        logger.info("Streaming: {} KB transferred", totalBytes / 1024);
                        startTime = currentTime;
                    }
                }

                logger.info("Stream completed. Total bytes: {}", totalBytes);

            } catch (IOException e) {
                logger.info("Stream interrupted: {}", e.getMessage());
            }

        } catch (Exception e) {
            logger.error("Error starting live stream", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try {
                response.getWriter().write("Stream error: " + e.getMessage());
            } catch (IOException ex) {
                logger.error("Failed to send error response", ex);
            }
        }
    }

    // Diagnostic endpoints
    @GetMapping("/diagnose/ping")
    public String ping() {
        return "Server is running - " + new Date();
    }

    @GetMapping("/diagnose/camera-urls")
    public String checkCameraUrls() {
        StringBuilder sb = new StringBuilder("Available Camera URLs:\n\n");
        for (int i = 0; i < CAMERA_URLS.length; i++) {
            sb.append(i + 1).append(". ").append(CAMERA_URLS[i]).append("\n");
        }
        return sb.toString();
    }

    @GetMapping("/diagnose/network")
    public String checkNetwork() {
        try {
            String host = new java.net.URL(PRIMARY_CAMERA_URL).getHost();
            boolean reachable = java.net.InetAddress.getByName(host).isReachable(5000);
            return "Camera " + host + " is " + (reachable ? "reachable" : "NOT reachable");
        } catch (Exception e) {
            return "Network check failed: " + e.getMessage();
        }
    }
}