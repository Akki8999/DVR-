package com.Doritech.Dahua;

import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DahuaRecordingDaysCounter {

    private static final String DAHUA_IP = "122.166.209.35";
    private static final int DAHUA_PORT = 90;
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin@123";

    public static void main(String[] args) {
        DahuaRecordingDaysCounter counter = new DahuaRecordingDaysCounter();
        counter.fetchRecordingData();
    }

    public void fetchRecordingData() {
        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope(DAHUA_IP, DAHUA_PORT),
                new UsernamePasswordCredentials(USERNAME, PASSWORD)
        );

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .build()) {

            // Replace this with the correct Dahua API endpoint for recording data
            String url = "http://" + DAHUA_IP + ":" + DAHUA_PORT +
                    "/cgi-bin/recordFinder.cgi?action=find&name=record&channel=0" +
                    "&starttime=2024-01-01T00:00:00Z&endtime=2024-01-02T00:00:00Z";

            HttpGet request = new HttpGet(url);
            request.setHeader("User-Agent", "Mozilla/5.0");

            System.out.println("Sending request to: " + url);
            HttpResponse response = httpClient.execute(request);

            int statusCode = response.getStatusLine().getStatusCode();
            System.out.println("Response Code: " + statusCode);

            if (statusCode == 200) {
                System.out.println("✅ Authentication successful. Reading response:");
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        response.getEntity().getContent()
                ));
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            } else if (statusCode == 401) {
                System.out.println("❌ Unauthorized - credentials are incorrect or access is restricted.");
            } else {
                System.out.println("⚠️ Unexpected response code: " + statusCode);
            }

        } catch (Exception e) {
            System.err.println("Error while connecting to Dahua NVR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}