package com.Doritech.Dahua;

import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class DahuaDigestAuth {

    private static final String DEVICE_IP = "122.166.209.35:90"; // Replace with your device IP
    private static final String USERNAME = "admin"; // Replace with your username
    private static final String PASSWORD = "admin@123"; // Replace with your password

    public static void main(String[] args) throws Exception {
        // Step 1: Get the Nonce, Realm, etc. from the 401 response
        Map<String, String> digestHeaders = getDigestHeaders();

        // Step 2: Construct Digest Authentication header
        String digestHeader = generateDigestHeader(digestHeaders);

        // Step 3: Send the actual request with Digest Authentication header
        sendRequestWithDigest(digestHeader);
    }

    private static Map<String, String> getDigestHeaders() throws IOException {
        // Prepare the URL for the Dahua NVR API
        String url = "http://" + DEVICE_IP + "/cgi-bin/api/storage/getBoundTime";

        // Create the initial request to get the 401 response
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);

        // Get the 401 response to obtain the 'WWW-Authenticate' header
        connection.connect();
        int responseCode = connection.getResponseCode();

        // Debugging: Print the response code and WWW-Authenticate header
        System.out.println("Response Code: " + responseCode);
        String authenticateHeader = connection.getHeaderField("WWW-Authenticate");
        System.out.println("WWW-Authenticate Header: " + authenticateHeader);

        if (responseCode != 401) {
            throw new IOException("Expected 401 Unauthorized response, but got " + responseCode);
        }

        return parseDigestHeader(authenticateHeader);
    }

    private static Map<String, String> parseDigestHeader(String authenticateHeader) {
        Map<String, String> digestHeaders = new HashMap<>();

        // Digest header example:
        // Digest realm="testrealm@example.com", qop="auth", nonce="dcd17739f4565a8d106559135f0710ad", opaque="5ccc069c403ebaf9f0171e9517f40e41"

        String[] params = authenticateHeader.split(", ");
        for (String param : params) {
            String[] keyValue = param.split("=");
            if (keyValue.length == 2) {
                digestHeaders.put(keyValue[0].trim(), keyValue[1].replace("\"", "").trim());
            }
        }

        // Debugging: Print out parsed digest headers
        System.out.println("Parsed Digest Headers: " + digestHeaders);
        return digestHeaders;
    }

    private static String generateDigestHeader(Map<String, String> digestHeaders) throws NoSuchAlgorithmException {
        String realm = digestHeaders.get("realm");
        if (realm == null || realm.isEmpty()) {
            realm = "default_realm"; // Use a default value if realm is missing
            System.out.println("Warning: Realm is missing in the response. Using default realm: " + realm);
        }

        String nonce = digestHeaders.get("nonce");
        String qop = digestHeaders.get("qop");
        String opaque = digestHeaders.get("opaque");

        // Using a random client nonce
        String cnonce = generateClientNonce();

        // Nonce count (this is the first request, so it's "00000001")
        String nc = "00000001";

        // URI for the resource you're accessing
        String uri = "/cgi-bin/api/storage/getBoundTime";

        // Create the response hash
        String hash = calculateMD5(USERNAME + ":" + realm + ":" + PASSWORD);
        String ha1 = hash;

        // Create the MD5 hash of the request path
        String ha2 = calculateMD5("POST:" + uri);

        // Log the calculated HA1, HA2 for debugging
        System.out.println("HA1: " + ha1);
        System.out.println("HA2: " + ha2);

        // Combine the hash values as per Digest Authentication spec
        String response = calculateMD5(ha1 + ":" + nonce + ":" + nc + ":" + cnonce + ":" + qop + ":" + ha2);

        // Log the final response
        System.out.println("Response: " + response);

        // Construct the Authorization header
        String digestHeader = "Digest username=\"" + USERNAME + "\", " +
                "realm=\"" + realm + "\", " +
                "nonce=\"" + nonce + "\", " +
                "uri=\"" + uri + "\", " +
                "qop=" + qop + ", " +
                "nc=" + nc + ", " +
                "cnonce=\"" + cnonce + "\", " +
                "response=\"" + response + "\", " +
                "opaque=\"" + opaque + "\"";

        // Debugging: Print the Digest Authentication header
        System.out.println("Digest Authorization Header: " + digestHeader);

        return digestHeader;
    }

    private static String generateClientNonce() {
        // Generate a random string as client nonce (e.g., using a simple UUID)
        return Long.toHexString(System.nanoTime());
    }

    private static String calculateMD5(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hashBytes = md.digest(input.getBytes());
        return toHex(hashBytes);
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static void sendRequestWithDigest(String digestHeader) throws IOException {
        // Send the POST request with the Digest Authorization header
        String url = "http://" + DEVICE_IP + "/cgi-bin/api/storage/getBoundTime";
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", digestHeader);
        connection.setDoOutput(true);

        // Send empty JSON as body
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = "{}".getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        int responseCode = connection.getResponseCode();
        System.out.println("Response Code: " + responseCode);
        if (responseCode == 200) {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String inputLine;
                StringBuffer response = new StringBuffer();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                System.out.println("Response: " + response.toString());
            }
        } else {
            System.out.println("Failed to authenticate.");
            // Print the full response for further debugging
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            System.out.println("Error Response: " + response.toString());
        }
    }
}