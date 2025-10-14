package com.Doritech.Dahua.Controller;

import com.Doritech.Dahua.GenericException.GenericException;
import com.Doritech.Dahua.Service.DahuaService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

@RestController
@RequestMapping("/api/dhauha")

public class DahuaController {
    @Autowired
    DahuaService dahuaClient;

    private static final String CAMERA_URL = "http://122.166.209.35:90/cgi-bin/mjpg/video.cgi?channel=1&subtype=0";
    private static final String USERNAME = "admin";  // Replace with your camera username
    private static final String PASSWORD = "admin@123";  // Replace with your camera password

    @GetMapping("/info")
    public ResponseEntity<Object> getCameraInfo(@RequestParam String cameraUrl, @RequestParam String cameraPassword, @RequestParam String cameraUserName
            , @RequestParam String host, @RequestParam String port,@RequestParam String panelSerialNo) throws IOException {


        return dahuaClient.fetchCameraInfo(cameraUrl, cameraPassword, cameraUserName, host, port,panelSerialNo);
    }


    @GetMapping("/getNvrTime")
    public ResponseEntity<Object> getNvrTime(@RequestParam String panelSerialNo) throws IOException {


        return dahuaClient.fetchNvrTime(panelSerialNo);
    }



    @PostMapping("/setNvrTime")
    public ResponseEntity<Object> setNvrTime(@RequestParam String panelSerialNo,@RequestParam String date ,@RequestParam String time) throws IOException {


        return dahuaClient.setNvrTime(panelSerialNo ,date,time);
    }


    @GetMapping("/getNvrVersion")
    public ResponseEntity<Object> getNvrVersion(@RequestParam String panelSerialNo) throws IOException {
        return dahuaClient.fetchNvrVersion(panelSerialNo);
    }


    @GetMapping("getNvrType")
    public ResponseEntity<Object> getNvrType(@RequestParam String panelSerialNo) throws IOException {
        return dahuaClient.fetchNvrType(panelSerialNo);
    }

    @GetMapping("/getNvrName")
    public ResponseEntity<Object> getNvrName(@RequestParam String panelSerialNo) throws IOException {
        return dahuaClient.fetchNvrName(panelSerialNo);
    }

    @GetMapping("/getNvrVender")
    public ResponseEntity<Object> getNvrVender(@RequestParam String panelSerialNo) throws IOException {
        return dahuaClient.fetchNvrVender(panelSerialNo);
    }



    @GetMapping("/getCameraLiveSnapShoot")
    public ResponseEntity<Object> getCameraLiveSnapShoot(@RequestParam String pannelSerialNo ,@RequestParam String channel ) throws IOException {

        return dahuaClient.fetchCameraLiveSnapShoot(pannelSerialNo, channel);
    }


@GetMapping("/getCameraLiveStream")
    public ResponseEntity<Object> getCameraLiveStream(@RequestParam String pannelSerialNo ,@RequestParam String channel ) throws IOException {

        return dahuaClient.fetchCameraLiveStream(pannelSerialNo, channel);
    }




    @GetMapping("/getCameraInfo")
    public ResponseEntity<Object>getAllNvrDetails(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.fetchAllNvrDetails(panelSerialNo);
    }


    @GetMapping("/getHardwareVersion")
    public ResponseEntity<Object>getHardwareVersion(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.getHardwareVersion(panelSerialNo);
    }

    @GetMapping("/getSoftwareInfo")
    public ResponseEntity<Object>getSoftwareInfo(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.getSoftwareInfo(panelSerialNo);
    }

@GetMapping("/getStorageInfo")
    public ResponseEntity<Object>getStorageInfo(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.getStorageInfo(panelSerialNo);
    }




    @GetMapping("/getChannelInfo")
    public ResponseEntity<Object>getCameraChannelInfo(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.getCameraChannelInfo(panelSerialNo);
    }

@PostMapping("/getTotalDaysOfRecording")
    public ResponseEntity<Object>getTotalDaysOfRecording(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.getTotalDaysOfRecording(panelSerialNo);
    }


@GetMapping("/portInfo")
    public ResponseEntity<Object>getPortInfo(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.getPortInfo(panelSerialNo);
    }


    @GetMapping("/getliveStream")
public ResponseEntity<Object>getLiveStream() throws Exception {

        byte[] imageBytes = dahuaClient.getLiveStream();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_JPEG_VALUE)
                .body(imageBytes);
    }



    @GetMapping("/stream")

    public void stream(HttpServletResponse response) {
        System.err.println("streaming");
        try {
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(
                    new AuthScope(null, -1),
                    new UsernamePasswordCredentials(USERNAME, PASSWORD)
            );

            CloseableHttpClient httpClient = HttpClients.custom()
                    .setDefaultCredentialsProvider(credentialsProvider)
                    .build();

            HttpGet httpGet = new HttpGet(CAMERA_URL);

            HttpResponse cameraResponse = httpClient.execute(httpGet);

            response.setContentType("multipart/x-mixed-replace; boundary=--boundary");

            try (InputStream inputStream = cameraResponse.getEntity().getContent();
                 OutputStream outputStream = response.getOutputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {

                    System.err.println("bytesRead = " + bytesRead);
                    outputStream.write(buffer, 0, bytesRead);
                    outputStream.flush();
                }

            } finally {
                EntityUtils.consume(cameraResponse.getEntity());
                httpClient.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendError(500, "Streaming error: " + e.getMessage());
            } catch (Exception ignored) {}
        }
    }

    @GetMapping("/bound-time")
    public ResponseEntity<String> getTime() {
        String result = dahuaClient.getBoundTime();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/createSessionForNVR")
    public ResponseEntity<Object> createSessionForNVR(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.createSessionForNVR(panelSerialNo);
    }


    @GetMapping("/getTotalDaysOfRecordingByStorage")
    public ResponseEntity<Object> getTotalDaysOfRecordingByStorage(@RequestParam String panelSerialNo) throws IOException, GenericException {
        return dahuaClient.getTotalDaysOfRecordingByStorage(panelSerialNo);
    }











}
