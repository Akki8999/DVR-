package com.Doritech.Dahua.Service;

import com.Doritech.Dahua.Dto.ApiMessage;
import com.Doritech.Dahua.Dto.ResponseDTO;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.auth.DigestScheme;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.net.ssl.*;
import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

@Service
public class CPPlusService {

    public String getDeviceInfo() {
        return callCameraApi(
                "http://192.168.1.30/cgi-bin/storageDevice.cgi?action=getDeviceAllInfo",
                "admin",
                "Admin@123"
        );
    }


    public ResponseEntity<Object> fetchNvrTime(String panelSerialNo) throws IOException {


        String responseBody = callCameraApi("http://192.168.1.30/cgi-bin/global.cgi?action=getCurrentTime", "admin", "Admin@123");
        String timeAndDate = extractResponseFromRawResponse(responseBody);


        Map<String, String> timeAndDateMap = Collections.singletonMap("NVR Time", timeAndDate);


        ResponseDTO<Object> dto = new ResponseDTO<Object>(Collections.singletonList(timeAndDateMap), Collections.singletonList(new ApiMessage("NVR time fetched successfully")), true);
        return new ResponseEntity<>(dto, HttpStatus.OK);


    }


    private String extractResponseFromRawResponse(String responseBody) {
        return Arrays.stream(responseBody.split("\n"))
                .map(line -> line.split("="))
                .map(parts -> parts[1].trim().replaceAll("\r", ""))
                .findFirst()
                .orElse(null);
    }


    private String callCameraApi(String url, String username, String password) {
System.out.println("URL: " + url);
        try {

            // ----- Disable SSL certificate validation -----
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{new X509TrustManager() {
                public void checkClientTrusted(X509Certificate[] xcs, String s) {
                }

                public void checkServerTrusted(X509Certificate[] xcs, String s) {
                }

                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            }}, new java.security.SecureRandom());

            SSLConnectionSocketFactory sslFactory =
                    new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);

            CredentialsProvider credsProvider = new BasicCredentialsProvider();
            credsProvider.setCredentials(AuthScope.ANY,
                    new UsernamePasswordCredentials(username, password));

            CloseableHttpClient client = HttpClients.custom()
                    .setDefaultCredentialsProvider(credsProvider)
                    .setSSLSocketFactory(sslFactory)
                    .build();

            HttpGet request = new HttpGet(url);

            // 1️⃣ First request to get Digest challenge
            HttpResponse response1 = client.execute(request);

            if (response1.getStatusLine().getStatusCode() == 401) {

                DigestScheme digest = new DigestScheme();
                digest.processChallenge(response1.getFirstHeader("WWW-Authenticate"));

                request.addHeader(digest.authenticate(
                        new UsernamePasswordCredentials(username, password),
                        request,
                        null
                ));

                // 2️⃣ Second request → authenticated
                HttpResponse response2 = client.execute(request);

                return EntityUtils.toString(response2.getEntity());
            }

            return EntityUtils.toString(response1.getEntity());

        } catch (Exception e) {
            return "Exception: " + e.getMessage();
        }
    }

    public ResponseEntity<Object> setTime(String sdsd ,String date ,String time) throws IOException {


        String responseBody = callCameraApi(
                "http://192.168.1.23:90/cgi-bin/global.cgi?action=setCurrentTime&time="
                        + date + "%" + time,
                "admin",
                "Admin@123"

        );


System.out.println(responseBody);

        ResponseDTO<Object> dto = new ResponseDTO<Object>(Collections.singletonList(responseBody), Collections.singletonList(new ApiMessage("NVR time fetched successfully")), true);
        return new ResponseEntity<>(dto, HttpStatus.OK);




    }
}
