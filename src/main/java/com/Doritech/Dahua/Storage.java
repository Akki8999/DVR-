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
import org.json.JSONArray;
import org.json.JSONObject;

public class Storage {

    public static void main(String[] args) {
        String apiUrl = "http://192.168.1.23:90/cgi-bin/api/storage/getBoundTime";
        String username = "admin";
        String password = "admin@123";
        String sessionId = "1810397272"; // Example session ID, replace with actual value

        // Creating channel list
        JSONArray channelList = new JSONArray();
        channelList.put(1);  // Add your specific channel numbers
        channelList.put(2);
        channelList.put(3);

        // Create the JSON request body
        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("channelList", channelList);
        jsonPayload.put("session", sessionId);  // Adding session ID if required

        try {
            BasicCredentialsProvider credsProvider = new BasicCredentialsProvider();
            credsProvider.setCredentials(
                    new AuthScope("192.168.1.23", 90),
                    new UsernamePasswordCredentials(username, password)
            );

            try (CloseableHttpClient httpClient = HttpClients.custom()
                    .setDefaultCredentialsProvider(credsProvider)
                    .build()) {

                HttpPost request = new HttpPost(apiUrl);
                request.setHeader("Content-Type", "application/json");

                // Set the request body
                request.setEntity(new StringEntity(jsonPayload.toString()));

                try (CloseableHttpResponse response = httpClient.execute(request)) {
                    int statusCode = response.getStatusLine().getStatusCode();
                    String responseBody = EntityUtils.toString(response.getEntity());

                    System.out.println("Status Code: " + statusCode);
                    System.out.println("Response Body: " + responseBody);

                    // If the request is successful (200 OK), parse the response
                    if (statusCode == 200) {
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        if (jsonResponse.has("time")) {
                            JSONArray timeArray = jsonResponse.getJSONArray("time");
                            for (int i = 0; i < timeArray.length(); i++) {
                                JSONObject timeObject = timeArray.getJSONObject(i);
                                System.out.println("Channel: " + timeObject.getInt("Channel"));
                                System.out.println("Start Time: " + timeObject.getString("StartTime"));
                                System.out.println("End Time: " + timeObject.getString("EndTime"));
                                System.out.println();
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }













}
