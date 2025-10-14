package com.Doritech.Dahua;

import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.HttpResponse;

public class DahuaTcpTest {

    public static void main(String[] args) throws Exception {
        String user = "admin";
        String password = "admin@123";
        String url = "http://122.166.209.35:90";
        //http://122.166.209.35:90/
        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope("122.166.209.35:90", 90),
                new UsernamePasswordCredentials(user, password));

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .build()) {

            HttpGet request = new HttpGet(url);
            HttpResponse response = httpClient.execute(request);
            System.err.println("Request: " + request);
            System.out.println("Response Code: " + response.getStatusLine().getStatusCode());
        }
    }
}
