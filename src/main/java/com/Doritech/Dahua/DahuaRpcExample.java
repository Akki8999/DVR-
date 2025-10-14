package com.Doritech.Dahua;

import java.io.*;
import java.net.*;
import java.util.*;

import org.json.JSONObject;

public class DahuaRpcExample {

    private static String baseUrl = "http://192.168.1.109/cgi-bin/global.cgi";
    private static String username = "admin";
    private static String password = "admin@123";
    private static String sessionId;

    public static void main(String[] args) throws Exception {
        if (login()) {
            getCurrentTime();
        } else {
            System.out.println("Login failed");
        }
    }

    private static boolean login() throws Exception {
        URL url = new URL("http://192.168.1.109:80/cgi-bin/global.cgi?action=login");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();

        con.setRequestMethod("POST");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/json");

        JSONObject loginPayload = new JSONObject();
        loginPayload.put("userName", username);
        loginPayload.put("password", password); // Usually needs to be hashed!
        loginPayload.put("version", "2.0");

        try (OutputStream os = con.getOutputStream()) {
            byte[] input = loginPayload.toString().getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        BufferedReader br = new BufferedReader(
            new InputStreamReader(con.getInputStream(), "utf-8")
        );

        StringBuilder response = new StringBuilder();
        String responseLine;
        while ((responseLine = br.readLine()) != null) {
            response.append(responseLine.trim());
        }

        JSONObject jsonResponse = new JSONObject(response.toString());
        System.out.println("Login response: " + jsonResponse.toString());

        if (jsonResponse.has("session")) {
            sessionId = jsonResponse.getString("session");
            return true;
        }

        return false;
    }

    private static void getCurrentTime() throws Exception {
        URL url = new URL("http://192.168.1.109/cgi-bin/global.cgi?action=getCurrentTime&session=" + sessionId);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(
            new InputStreamReader(con.getInputStream(), "utf-8")
        );

        StringBuilder response = new StringBuilder();
        String responseLine;
        while ((responseLine = br.readLine()) != null) {
            response.append(responseLine.trim());
        }

        System.out.println("Current time: " + response.toString());
    }
}
