package com.Doritech.Dahua;

import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.auth.DigestSchemeFactory;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.auth.AuthSchemeProvider;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;

public class DahuaCameraClient {
    public static void main(String[] args) {
        String url = "http://192.168.1.23:90/cgi-bin/devVideoInput.cgi?action=getFocusStatus&channel=1";
        String username = "admin";
        String password = "admin@123";

        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope("192.168.1.23", 90),
                new UsernamePasswordCredentials(username, password)
        );

        // Support Digest authentication
        HashMap<String, AuthSchemeProvider> authSchemeRegistry = new HashMap<>();
        authSchemeRegistry.put("Digest", new DigestSchemeFactory());

        try (CloseableHttpClient client = HttpClientBuilder.create()
                .setDefaultCredentialsProvider(credsProvider)
                .setDefaultAuthSchemeRegistry(RegistryBuilder.<AuthSchemeProvider>create()
                        .register("Digest", new DigestSchemeFactory())
                        .build())
                .build()) {

            HttpGet request = new HttpGet(url);
            HttpResponse response = client.execute(request);

            System.out.println("HTTP Status Code: " + response.getStatusLine().getStatusCode());

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.getEntity().getContent())
            );

            String line;
            System.out.println("Response from camera:");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
