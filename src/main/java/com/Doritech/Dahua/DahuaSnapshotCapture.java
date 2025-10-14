package com.Doritech.Dahua;

import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class DahuaSnapshotCapture {

    public static void main(String[] args) {
        String cameraIp = "192.168.1.23";
        int port = 90;
        String username = "admin";
        String password = "admin@123";
        String snapshotUrl = "http://" + cameraIp + ":" + port + "/cgi-bin/snapshot.cgi?channel=1";
       // String snapshotUrl = "http://" + cameraIp + ":" + port + "/cgi-bin/snapshot.cgi";
        System.err.println("Snapshot URL: " + snapshotUrl);

        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope(cameraIp, port),
                new UsernamePasswordCredentials(username, password)
        );

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .build()) {

            HttpGet httpGet = new HttpGet(snapshotUrl);
            HttpResponse response = httpClient.execute(httpGet);

            int statusCode = response.getStatusLine().getStatusCode();
            System.out.println("Response Code: " + statusCode);

            if (statusCode == 200) {
                InputStream inputStream = response.getEntity().getContent();
                OutputStream outputStream = new FileOutputStream("snapshot.jpg");

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                outputStream.close();
                inputStream.close();
                System.out.println("Snapshot saved as snapshot.jpg");
            } else {
                System.out.println("Failed to get snapshot. Status: " + statusCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
