package com.Doritech.Dahua.Service;

import com.Doritech.Dahua.Dto.StorageInfo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.Base64;

@Service
public class DhauhaDVRService {
    
    @Value("${dvr.ip}")
    private String dvrIp;
    
    @Value("${dvr.username}")
    private String username;
    
    @Value("${dvr.password}")
    private String password;

    // Dhauha DVR API endpoints
    private static final String STORAGE_INFO_URL = "http://%s/api/storage?format=json";
    private static final String RECORDING_INFO_URL = "http://%s/api/record/search?action=find";

    // Common Dhauha DVR API endpoints to try
    private final String[] STORAGE_ENDPOINTS = {
            "http://%s:%d/cgi-bin/storage.cgi?action=getStatus",
            "http://%s:%d/api/hddinfo",
            "http://%s:%d/ISAPI/ContentMgmt/Storage",
            "http://%s:%d/cgi-bin/configManager.cgi?action=getConfig&name=Storage",
            "http://%s:%d/cgi-bin/magicBox.cgi?action=getSystemInfo",
            "http://%s:%d/cgi-bin/storageDevice.cgi?action=factory.getCollect",
            "http://%s:%d/api/system/deviceinfo",
            "http://%s:%d/api/status"
    };

    public StorageInfo getStorageInfo() {
        for (String endpoint : STORAGE_ENDPOINTS) {
            try {
                String url = String.format(endpoint, dvrIp, 90); // Your port 90
                System.out.println("Trying: " + url);



                String response = getDeviceInfo("http://" + dvrIp + endpoint, password, username, dvrIp, "90");


                if (true) {
                  System.out.println("Success for endpoint: " + endpoint);
                    return parseDhauhaStorageResponse(response);
                }
            } catch (Exception e) {
                System.out.println("Failed for endpoint: " + endpoint + " - " + e.getMessage());
                // Continue to next endpoint
            }
        }
        throw new RuntimeException("All storage endpoints failed");
    }

    // Also try device info to see what APIs are available
    public String getDeviceInfo() {
        String[] infoEndpoints = {
                "http://%s:%d/cgi-bin/magicBox.cgi?action=getSystemInfo",
                "http://%s:%d/api/System/deviceInfo",
                "http://%s:%d/cgi-bin/configManager.cgi?action=getConfig&name=System"
        };

        for (String endpoint : infoEndpoints) {
            try {
                String url = String.format(endpoint, dvrIp, 90);
                RestTemplate restTemplate = createRestTemplate();
                ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

                if (response.getStatusCode().is2xxSuccessful()) {
                    return response.getBody();
                }
            } catch (Exception e) {
                // Continue
            }
        }
        return "No device info endpoint found";
    }

    public int getRecordingDays() {
        try {
            // Get recording summary from Dhauha DVR
            String url = String.format(RECORDING_INFO_URL, dvrIp);

            // Create request to find recording range
            String requestBody = """
                {
                    "condition": {
                        "startTime": "20240101000000",
                        "endTime": "20241231235959"
                    }
                }
                """;

            RestTemplate restTemplate = createRestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            return parseRecordingDays(response.getBody());

        } catch (Exception e) {
            // Fallback: calculate from storage info
            return calculateDaysFromStorage();
        }
    }

    private StorageInfo parseDhauhaStorageResponse(String jsonResponse) {
        // Parse Dhauha DVR storage response
        /*
        Example response:
        {
            "storage": {
                "totalSize": 1000000000000,
                "freeSize": 300000000000,
                "usedSize": 700000000000
            }
        }
        */

        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode root = mapper.readTree(jsonResponse);
            JsonNode storage = root.path("storage");

            long totalSize = storage.path("totalSize").asLong();
            long freeSize = storage.path("freeSize").asLong();
            long usedSize = storage.path("usedSize").asLong();

            StorageInfo info = new StorageInfo();
            info.setTotalSpace(totalSize);
            info.setFreeSpace(freeSize);
            info.setUsedSpace(usedSize);

            return info;

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse storage response");
        }
    }

    private int parseRecordingDays(String jsonResponse) {
        // Parse recording search response to find actual recording days
        /*
        Example response:
        {
            "result": true,
            "total": 45,
            "records": [...]
        }
        */
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode root = mapper.readTree(jsonResponse);
            return root.path("total").asInt(); // This might be total recordings, adjust as needed

        } catch (Exception e) {
            return calculateDaysFromStorage();
        }
    }

    private int calculateDaysFromStorage() {
        StorageInfo storage = getStorageInfo();

        // Calculate based on storage usage
        // Assumptions for Dhauha DVR:
        // - 4 cameras
        // - 2 Mbps per camera
        // - 24 hours recording

        long dailyStorageBytes = calculateDailyStorage();
        return (int) (storage.getUsedSpace() / dailyStorageBytes);
    }

    private long calculateDailyStorage() {
        int cameraCount = 4; // Adjust based on your setup
        int bitratePerCamera = 2048; // 2 Mbps in kbps
        int recordingHours = 24;

        // Calculate daily storage in bytes
        long bitsPerDay = (long) cameraCount * bitratePerCamera * 1000 * recordingHours * 3600;
        return bitsPerDay / 8; // Convert to bytes
    }

    private RestTemplate createRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();

        // Add basic authentication
        restTemplate.getInterceptors().add((request, body, execution) -> {
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            request.getHeaders().add("Authorization", "Basic " + encodedAuth);
            return execution.execute(request, body);
        });

        return restTemplate;
    }






    public String getDeviceInfo(String cameraUrl, String cameraPassword, String cameraUserName, String host, String port) throws IOException {


        ///  log.info("Dhauha service ::getDeviceInfo method called with cameraUrl: {}, cameraUserName: {}, host: {}, port: {} ,cameraPassword :{}", cameraUrl, cameraUserName, host, port, cameraPassword);

        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope(host, Integer.parseInt(port)),
                new UsernamePasswordCredentials(cameraUserName, cameraPassword)
        );

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .build()) {
            String url = URLEncoder.encode(cameraUrl);
            System.out.println("Encoded URL: " + url);
            HttpGet request = new HttpGet(cameraUrl);

            HttpResponse response = httpClient.execute(request);
            int statusCode = response.getStatusLine().getStatusCode();

            System.out.println("Status Code: " + statusCode);
            if (200 != statusCode) {
                // throw new GenericException("Unable to connect to Dahua camera, please check the camera URL and credentials");
            }
            String responseBody = EntityUtils.toString(response.getEntity());

            System.out.println("Status Code: " + statusCode);
     //       log.info("Dhauha service ::getDeviceInfo method response: {}", responseBody);
            return responseBody;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }



}