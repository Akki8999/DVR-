package com.Doritech.Dahua.Service;

import com.Doritech.Dahua.Dto.*;
import com.Doritech.Dahua.Entity.NvrDetails;
import com.Doritech.Dahua.GenericException.GenericException;
import com.Doritech.Dahua.Repository.NvrDetailsRepo;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.opencv_core.Mat;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.Collections.singletonList;

@Log4j2
@Service
public class DahuaService {

    @Autowired
    NvrDetailsRepo nvrDetailsRepo;

    Map<String, String> sessionId = new HashMap<>();
    private final RestTemplate restTemplate = new RestTemplate();

    private final String baseUrl = "http://122.166.209.35:90";

    public ResponseEntity<Object> fetchCameraInfo(String cameraUrl, String cameraPassword, String cameraUserName, String host, String port, String pannelSerialNo) throws IOException {
        log.info("Fetching camera info from URL:  {} ", cameraUrl);
        String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/magicBox.cgi?action=getSystemInfoNew", "admin@123", "admin", "192.168.1.23", "90");

        DeviceInfo deviceInfo = new DeviceInfo();
        String[] lines = responseBody.split("\n");
        for (String line : lines) {
            String[] parts = line.split("=");
            if (parts.length == 2) {
                String key = parts[0].trim();
                String value = parts[1].trim().replaceAll("\r", "");

                switch (key) {
                    case "serialNumber":
                        deviceInfo.setSerialNumber(value);
                        break;
                    case "deviceType":
                        deviceInfo.setDeviceType(value);
                        break;
                    case "processor":
                        deviceInfo.setProcessor(value);
                        break;
                    case "updateSerial":
                        deviceInfo.setUpdateSerial(value);
                        break;
                }
            }
        }

        System.err.println(deviceInfo.toString());
        nvrDetailsRepo.findByPanelSerialNo(pannelSerialNo).ifPresentOrElse(
                nvrDetails1 -> {
                    nvrDetails1.setSerialNumber(deviceInfo.getSerialNumber());
                    nvrDetails1.setDeviceType(deviceInfo.getDeviceType());
                    nvrDetails1.setProcessor(deviceInfo.getProcessor());
                    nvrDetails1.setUpdateSerial(deviceInfo.getUpdateSerial());
                    nvrDetails1.setPanelSerialNo(pannelSerialNo);

                    nvrDetailsRepo.save(nvrDetails1);
                },
                () -> {
                    NvrDetails newNvrDetails = new NvrDetails();
                    newNvrDetails.setSerialNumber(deviceInfo.getSerialNumber());
                    newNvrDetails.setDeviceType(deviceInfo.getDeviceType());
                    newNvrDetails.setProcessor(deviceInfo.getProcessor());
                    newNvrDetails.setUpdateSerial(deviceInfo.getUpdateSerial());
                    newNvrDetails.setPanelSerialNo(pannelSerialNo);
                    System.err.println("save datata............................");
                    nvrDetailsRepo.save(newNvrDetails);
                }
        );


        log.info("Camera info fetched successfully: {}", deviceInfo);
        ResponseDTO<Object> responseDTO = new ResponseDTO<Object>(singletonList(deviceInfo), singletonList(new ApiMessage("Camera info fetched successfully")), true);
        return new ResponseEntity<>(responseDTO, HttpStatus.OK);


    }


    public String getDeviceInfo(String cameraUrl, String cameraPassword, String cameraUserName, String host, String port) throws IOException {
        log.info("Dhauha service ::getDeviceInfo method called with cameraUrl: {}, cameraUserName: {}, host: {}, port: {} ,cameraPassword :{}", cameraUrl, cameraUserName, host, port, cameraPassword);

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
            log.info("Dhauha service ::getDeviceInfo method response: {}", responseBody);
            return responseBody;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }


    public ResponseEntity<Object> fetchNvrTime(String panelSerialNo) throws IOException {

//cgi-bin/magicBox.cgi?action=getSystemInfoNew
        String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/global.cgi?action=getCurrentTime", "admin@123", "admin", "192.168.1.23", "90");
        System.err.println(responseBody);
        String timeAndDate = extractResponseFromRawResponse(responseBody);
        ResponseDTO<Object> dto = new ResponseDTO<Object>(Collections.singletonList(timeAndDate), Collections.singletonList(new ApiMessage("NVR time fetched successfully")), true);
        nvrDetailsRepo.findByPanelSerialNo(panelSerialNo).ifPresentOrElse(
                nvrDetails1 -> {
                    nvrDetails1.setPanelSerialNo(panelSerialNo);
                    nvrDetails1.setNvrTime(timeAndDate);
                    nvrDetailsRepo.save(nvrDetails1);
                },
                () -> {

                    NvrDetails newNvrDetails = new NvrDetails();
                    newNvrDetails.setNvrTime(timeAndDate);
                    newNvrDetails.setPanelSerialNo(panelSerialNo);
                    nvrDetailsRepo.save(newNvrDetails);

                }
        );


        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    public ResponseEntity<Object> fetchNvrVersion(String panelSerialNo) throws IOException {
        String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/magicBox.cgi?action=getHardwareVersion", "admin@123", "admin", "192.168.1.23", "90");
        String version = extractResponseFromRawResponse(responseBody);
        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(version), singletonList(new ApiMessage("NVR version fetched successfully")), true);


        nvrDetailsRepo.findByPanelSerialNo(panelSerialNo).ifPresentOrElse(
                nvrDetails1 -> {
                    nvrDetails1.setPanelSerialNo(panelSerialNo);
                    nvrDetails1.setNvrVersion(version);


                    nvrDetailsRepo.save(nvrDetails1);
                },
                () -> {

                    NvrDetails newNvrDetails = new NvrDetails();
                    newNvrDetails.setNvrVersion(version);

                    newNvrDetails.setPanelSerialNo(panelSerialNo);
                    nvrDetailsRepo.save(newNvrDetails);

                }
        );


        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    private String extractResponseFromRawResponse(String responseBody) {
        return Arrays.stream(responseBody.split("\n"))
                .map(line -> line.split("="))
                .map(parts -> parts[1].trim().replaceAll("\r", ""))
                .findFirst()
                .orElse(null);
    }

    public ResponseEntity<Object> fetchNvrType(String panelSerialNo) throws IOException {
        String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/magicBox.cgi?action=getDeviceType", "admin@123", "admin", "192.168.1.23", "90");
        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(extractResponseFromRawResponse(responseBody)), singletonList(new ApiMessage("NVR type fetched successfully")), true);
        nvrDetailsRepo.findByPanelSerialNo(panelSerialNo).ifPresentOrElse(
                nvrDetails1 -> {
                    nvrDetails1.setPanelSerialNo(panelSerialNo);
                    nvrDetails1.setNvrType(extractResponseFromRawResponse(responseBody));

                    nvrDetailsRepo.save(nvrDetails1);
                },
                () -> {

                    NvrDetails newNvrDetails = new NvrDetails();
                    newNvrDetails.setNvrType(extractResponseFromRawResponse(responseBody));
                    newNvrDetails.setPanelSerialNo(panelSerialNo);
                    nvrDetailsRepo.save(newNvrDetails);

                }
        );


        return new ResponseEntity<>(dto, HttpStatus.OK);


    }

    public ResponseEntity<Object> fetchNvrName(String panelSerialNo) throws IOException {
        String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/magicBox.cgi?action=getMachineName", "admin@123", "admin", "192.168.1.23", "90");

        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(extractResponseFromRawResponse(responseBody)), singletonList(new ApiMessage("fetchNvrName fetched successfully")), true);

        nvrDetailsRepo.findByPanelSerialNo(panelSerialNo).ifPresentOrElse(
                nvrDetails1 -> {
                    nvrDetails1.setSerialNumber(panelSerialNo);
                    nvrDetails1.setNvrName(extractResponseFromRawResponse(responseBody));

                    nvrDetails1.setPanelSerialNo(panelSerialNo);
                    nvrDetailsRepo.save(nvrDetails1);
                },
                () -> {

                    NvrDetails newNvrDetails = new NvrDetails();
                    newNvrDetails.setNvrName(extractResponseFromRawResponse(responseBody));
                    newNvrDetails.setPanelSerialNo(panelSerialNo);
                    nvrDetailsRepo.save(newNvrDetails);

                }
        );


        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    public ResponseEntity<Object> fetchNvrVender(String panelSerialNo) throws IOException {


        String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/magicBox.cgi?action=getVendor", "admin@123", "admin", "192.168.1.23", "90");

        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(extractResponseFromRawResponse(responseBody)), singletonList(new ApiMessage("fetchNvrName fetched successfully")), true);


        nvrDetailsRepo.findByPanelSerialNo(panelSerialNo).ifPresentOrElse(
                nvrDetails1 -> {
                    nvrDetails1.setSerialNumber(panelSerialNo);
                    nvrDetails1.setVendorInfo(extractResponseFromRawResponse(responseBody));
                    nvrDetails1.setPanelSerialNo(panelSerialNo);
                    nvrDetailsRepo.save(nvrDetails1);
                },
                () -> {
                    String vendor = extractResponseFromRawResponse(responseBody);
                    if (vendor != null && !vendor.isEmpty()) {
                        NvrDetails newNvrDetails = new NvrDetails();
                        newNvrDetails.setVendorInfo(vendor);
                        newNvrDetails.setPanelSerialNo(panelSerialNo);
                        nvrDetailsRepo.save(newNvrDetails);
                    }
                }
        );

        return new ResponseEntity<>(dto, HttpStatus.OK);

    }


    public byte[] getLiveSnapShoot(String url, String cameraPassword, String cameraUserName, String host, String port) throws IOException {

        log.info("DahuaService :: getLiveSnapShoot method called with url: {}, cameraUserName: {}, host: {}, port: {} ,cameraPassword :{}", url, cameraUserName, host, port, cameraPassword);

        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope(host, Integer.parseInt(port)),
                new UsernamePasswordCredentials(cameraUserName, cameraPassword)
        );

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .build()) {
            HttpGet request = new HttpGet(url);
            HttpResponse response = httpClient.execute(request);
            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode == 200) {
                InputStream inputStream = response.getEntity().getContent();
                byte[] snapshotData = inputStream.readAllBytes();
                inputStream.close();
                log.info("Snapshot retrieved successfully.");
                return snapshotData;
            } else {
                throw new GenericException("Failed to get snapshot. Status: " + statusCode);
            }
        } catch (GenericException e) {
            throw new RuntimeException(e);
        }

    }

    public ResponseEntity<Object> fetchCameraLiveSnapShoot(String pannelSerialNo, String channel) throws IOException {

        String cameraIp = "192.168.1.23";
        int port = 90;
        String username = "admin";
        String password = "admin@123";
        String snapshotUrl = "http://" + cameraIp + ":" + port + "/cgi-bin/snapshot.cgi?channel=" + channel;
        // String snapshotUrl = "http://" + cameraIp + ":" + port + "/cgi-bin/snapshot.cgi?channel=1";
        System.err.println("Snapshot URL: " + snapshotUrl);
        byte[] snapshotData = getLiveSnapShoot(snapshotUrl, password, username, cameraIp, String.valueOf(port));
        System.err.println("Snapshot data: " + snapshotData);

        return ResponseEntity
                .ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(snapshotData);

    }

    public ResponseEntity<Object> fetchCameraLiveStream(String pannelSerialNo, String channel) {


        return null;
    }


    public ResponseEntity<Object> fetchAllNvrDetails(String panelSerialNo) throws GenericException {

        NvrDetails nvrDetails = nvrDetailsRepo.findByPanelSerialNo(panelSerialNo).orElseThrow(() -> new GenericException("NVR not found"));


        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(nvrDetails), singletonList(new ApiMessage("NVR details fetched successfully")), true);

        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    public ResponseEntity<Object> getHardwareVersion(String panelSerialNo) throws IOException {

        {
            String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/magicBox.cgi?action=getHardwareVersion", "admin@123", "admin", "192.168.1.23", "90");

            ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(extractResponseFromRawResponse(responseBody)), singletonList(new ApiMessage("fetchNvrName fetched successfully")), true);

            nvrDetailsRepo.findByPanelSerialNo(panelSerialNo).ifPresentOrElse(
                    nvrDetails1 -> {
                        nvrDetails1.setSerialNumber(panelSerialNo);
                        nvrDetails1.setHardwareVersion(extractResponseFromRawResponse(responseBody));

                        nvrDetails1.setPanelSerialNo(panelSerialNo);
                        nvrDetailsRepo.save(nvrDetails1);
                    },
                    () -> {

                        NvrDetails newNvrDetails = new NvrDetails();


                        newNvrDetails.setHardwareVersion(extractResponseFromRawResponse(responseBody));

                        newNvrDetails.setPanelSerialNo(panelSerialNo);
                        nvrDetailsRepo.save(newNvrDetails);

                    }
            );


            return new ResponseEntity<>(dto, HttpStatus.OK);
        }


    }

    public ResponseEntity<Object> getSoftwareInfo(String panelSerialNo) throws IOException {


        String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/magicBox.cgi?action=getHardwareVersion", "admin@123", "admin", "192.168.1.23", "90");

        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(extractResponseFromRawResponse(responseBody)), singletonList(new ApiMessage("fetchNvrName fetched successfully")), true);

        nvrDetailsRepo.findByPanelSerialNo(panelSerialNo).ifPresentOrElse(
                nvrDetails1 -> {
                    nvrDetails1.setSerialNumber(panelSerialNo);
                    nvrDetails1.setSoftwareInfo(extractResponseFromRawResponse(responseBody));

                    nvrDetails1.setPanelSerialNo(panelSerialNo);
                    nvrDetailsRepo.save(nvrDetails1);
                },
                () -> {

                    NvrDetails newNvrDetails = new NvrDetails();


                    newNvrDetails.setSoftwareInfo(extractResponseFromRawResponse(responseBody));

                    newNvrDetails.setPanelSerialNo(panelSerialNo);
                    nvrDetailsRepo.save(newNvrDetails);

                }
        );


        return new ResponseEntity<>(dto, HttpStatus.OK);
    }


    public ResponseEntity<Object> getStorageInfo(String panelSerialNo) throws IOException {

        String responseBody = getDeviceInfo(
                "http://192.168.1.30:80/cgi-bin/storageDevice.cgi?action=getDeviceAllInfo",
                "Admin@123", "admin", "192.168.1.23", "80");

        String[] lines = responseBody.split("\\r?\\n"); // More reliable split

        Map<String, SlotDetails> slotMap = new HashMap<>();

        for (String line : lines) {
            String[] splitByEquals = line.split("=");
            if (splitByEquals.length != 2) continue;

            String keyPath = splitByEquals[0].trim();
            String value = splitByEquals[1].trim();
            String[] pathParts = keyPath.split("\\.");

            if (pathParts.length >= 4 && pathParts[2].startsWith("Detail[")) {
                String infoIndex = pathParts[1].replaceAll("[^\\d]", "");
                String slotKey = pathParts[0] + ".info[" + infoIndex + "]";
                String key = pathParts[3].toLowerCase();

                SlotDetails slot = slotMap.computeIfAbsent(slotKey, k -> new SlotDetails());

                switch (key) {
                    case "totalbytes" -> {
                        try {
                            double totalBytes = Double.parseDouble(value);


                            System.err.println(convertHardDiskDataToTb(totalBytes));


                            slot.addToTotalBytes(convertHardDiskDataToTb(totalBytes));
                        } catch (NumberFormatException e) {
                            log.error("Invalid TotalBytes: {}", value);
                        }
                    }
                    case "usedbytes" -> {
                        try {
                            double used = Double.parseDouble(value);

                            slot.addToUsedBytes(convertHardDiskDataToTb(used));

                        } catch (NumberFormatException e) {
                            log.error("Invalid UsedBytes: {}", value);
                        }
                    }
                }

            } else if (pathParts.length == 3) {
                // Slot-level parsing (name, state, healthdataflag)
                String infoIndex = pathParts[1].replaceAll("[^\\d]", "");
                String slotKey = pathParts[0] + ".info[" + infoIndex + "]";
                String key = pathParts[2].toLowerCase();

                SlotDetails slot = slotMap.computeIfAbsent(slotKey, k -> new SlotDetails());

                switch (key) {
                    case "name" -> slot.setName(value);
                    case "state" -> slot.setState(value);
                    case "healthdataflag" -> slot.setHealthDataFlag(value);
                    default -> log.warn("Unhandled slot-level key: {}", key);
                }
            }
        }

        for (SlotDetails slot : slotMap.values()) {
            if (slot.getTotalBytes() > 0) {
                String usage = usagePercentage(slot.getTotalBytes(), slot.getUsedBytes());

                slot.setUsagePercentage(usage);


            }
        }

        System.err.println("Slot Details: " + slotMap);


        ResponseDTO<Object> dto = new ResponseDTO<>(
                singletonList(slotMap),
                singletonList(new ApiMessage("fetchNvrName fetched successfully")),
                true
        );

        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    public String usagePercentage(double totalBytes, double usedBytes) {
        if (totalBytes == 0) {
            return "0.00%";
        }
        double percentage = (usedBytes / totalBytes) * 100;
        double rounded = Math.round(percentage * 100.0) / 100.0;
        return rounded + "%";
    }


    public static Double convertHardDiskDataToTb(Double bytes) {
        double tb = bytes / (1024.0 * 1024 * 1024);
        return Math.round(tb * 100.0) / 100.0;
    }


    public ResponseEntity<Object> getCameraChannelInfo(String panelSerialNo) throws IOException {
        try {
            String responseBody = getDeviceInfo(
                    "http://192.168.1.23:90/cgi-bin/LogicDeviceManager.cgi?action=getCameraAll",
                    "admin@123", "admin", "192.168.1.23", "90"
            );
            log.info("Response Body:\n{}", responseBody);

            String[] lines = responseBody.split("\\r?\\n");
            Map<String, CameraChannelDetails> detailMap = new HashMap<>();

            for (String line : lines) {
                if (!line.contains("=")) continue;

                String[] splitByEquals = line.split("=", 2);
                if (splitByEquals.length != 2) continue;

                String keyPath = splitByEquals[0].trim();
                String value = splitByEquals[1].trim();

                Matcher matcher = Pattern.compile("camera\\[(\\d+)](?:\\.DeviceInfo(?:\\.VideoInputs\\[\\d+])?)?\\.(.+)").matcher(keyPath);
                if (!matcher.matches()) continue;
                //  String index = matcher.group(1);  // No +1

                String index = String.valueOf(Integer.parseInt(matcher.group(1)) + 1);
                String property = matcher.group(2);
                String cameraKey = "Channel[" + index + "]";
                System.err.println(cameraKey);
                CameraChannelDetails channel = detailMap.computeIfAbsent(cameraKey, k -> {
                    CameraChannelDetails ccd = new CameraChannelDetails();
                    ccd.setChannelName(cameraKey);
                    return ccd;
                });


                if (property.equals("Enable") && value.equals("false")) {
                    System.err.println("Camera is disabled, skipping further processing for this channel.");
                    continue;
                }
                System.err.println("Property: and value: " + property + " = " + value);
                switch (property) {
                    case "Enable" -> channel.setEnabled(Boolean.parseBoolean(value));
                    case "Address" -> channel.setIpAddress(value);
                    case "Name" -> channel.setName(value);
                    case "Mac" -> channel.setMac(value);
                    case "DeviceType" -> channel.setDeviceType(value);
                    case "DeviceClass" -> channel.setCameraName(value);

                    case "SerialNo" -> channel.setSerialNo(value);
                    default -> log.debug("Unhandled property: {} = {}", property, value);


                }
            }


            System.err.println("Channel Details: " + detailMap.size());
            System.err.println("Channel Details: " + detailMap.values());

            List<CameraChannelDetails> channelDetailsList = new ArrayList<>(detailMap.values());


            channelDetailsList.forEach(channelDetails -> {
                        channelDetails.setConnected(isDeviceConnected(channelDetails));
                        channelDetails.setVendor("Dahua");
                    }
            );
            long totalCameras = channelDetailsList.size() - 1;
            long totalConnected = channelDetailsList.stream().filter(CameraChannelDetails::isConnected).count();
            long totalDisconnected = totalCameras - totalConnected;


            CameraChannelCount dtoList = new CameraChannelCount();
            dtoList.setTotalCamera(String.valueOf(totalCameras));
            dtoList.setDisconnectCamera(String.valueOf(totalDisconnected));
            dtoList.setConnectCamera(String.valueOf(totalConnected));
            dtoList.setCameraChannelDetails(channelDetailsList.stream().filter(CameraChannelDetails::isConnected).toList());
            ResponseDTO<Object> dto = new ResponseDTO<>(
                    Collections.singletonList(dtoList),
                    Collections.singletonList(new ApiMessage("Camera channel details fetched successfully")),
                    true
            );


            return new ResponseEntity<>(dto, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Failed to fetch camera channel details", e);
            ResponseDTO<Object> errorDto = new ResponseDTO<>(
                    null,
                    Collections.singletonList(new ApiMessage("Error fetching camera details: " + e.getMessage())),
                    false
            );
            return new ResponseEntity<>(errorDto, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }




    public ResponseEntity<Object> getChannelNoForStream(String panelSerialNo) throws IOException {
        try {
            String responseBody = getDeviceInfo(
                    "http://192.168.1.23:80/cgi-bin/LogicDeviceManager.cgi?action=getCameraAll",
                    "admin@123", "admin", "192.168.1.23", "80"
            );
            log.info("Response Body:\n{}", responseBody);

            String[] lines = responseBody.split("\\r?\\n");
            Map<String, CameraChannelDetails> detailMap = new HashMap<>();

            for (String line : lines) {
                if (!line.contains("=")) continue;

                String[] splitByEquals = line.split("=", 2);
                if (splitByEquals.length != 2) continue;

                String keyPath = splitByEquals[0].trim();
                String value = splitByEquals[1].trim();

                Matcher matcher = Pattern.compile("camera\\[(\\d+)](?:\\.DeviceInfo(?:\\.VideoInputs\\[\\d+])?)?\\.(.+)").matcher(keyPath);
                if (!matcher.matches()) continue;

                String index = String.valueOf(Integer.parseInt(matcher.group(1)) + 1);
                String property = matcher.group(2);
                String cameraKey = "Channel[" + index + "]";

                CameraChannelDetails channel = detailMap.computeIfAbsent(cameraKey, k -> {
                    CameraChannelDetails ccd = new CameraChannelDetails();
                    ccd.setChannelName(cameraKey);
                    return ccd;
                });

                switch (property) {
                    case "Enable" -> channel.setEnabled(Boolean.parseBoolean(value));
                    case "Address" -> channel.setIpAddress(value);
                    case "Name" -> channel.setName(value);
                    case "Mac" -> channel.setMac(value);
                    case "DeviceType" -> channel.setDeviceType(value);
                    case "DeviceClass" -> channel.setCameraName(value);
                    case "SerialNo" -> channel.setSerialNo(value);
                }
            }

            // Build list of all cameras
            List<CameraChannelDetails> allChannels = new ArrayList<>(detailMap.values());

            // Filter connected channels and extract numeric IDs
            List<Integer> connectedChannelNumbers = allChannels.stream()
                    .peek(ch -> {
                        ch.setConnected(isDeviceConnected(ch));
                        ch.setVendor("Dahua");
                    })
                    .filter(CameraChannelDetails::isConnected)
                    .map(ch -> {
                        Matcher m = Pattern.compile("Channel\\[(\\d+)]").matcher(ch.getChannelName());
                        return m.find() ? Integer.parseInt(m.group(1)) : null;
                    })
                    .filter(Objects::nonNull)
                    .sorted()
                    .toList();

            // Build clean custom response
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("totalConnected", connectedChannelNumbers.size());
            response.put("connectedChannels", connectedChannelNumbers);

            return new ResponseEntity<>(response, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Failed to fetch camera channel details", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error fetching camera details: " + e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    public Boolean isDeviceConnected(CameraChannelDetails channel) {


        return channel.isEnabled()
                && channel.getIpAddress() != null
                && channel.getMac() != null
                && !channel.getMac().equalsIgnoreCase("ff:ff:ff:ff:ff:ff")
                && channel.getChannelName() != null
                && !channel.getChannelName().isEmpty();


    }


    public ResponseEntity<Object> getTotalDaysOfRecording(String panelSerialNo) throws IOException {


        String jsonPayload = "{ \"channelList\": [1, 2, 3, 4, 5] }";
        String url = URLEncoder.encode("http://192.168.1.23:90/cgi-bin/api/storage/getBoundTime");
        System.out.println("Encoded URL: " + url);

        String responseBody = postDeviceInfo(
                url,
                "admin@123",
                "admin",
                "192.168.1.23",
                "90",
                jsonPayload
        );


        System.err.println("Response Body:\n" + responseBody);
        return null;
    }


    public String postDeviceInfo(String cameraUrl, String cameraPassword, String cameraUserName, String host, String port, String jsonPayload) throws IOException {
        log.info("Dahua service ::postDeviceInfo called with cameraUrl: {}, cameraUserName: {}, host: {}, port: {}", cameraUrl, cameraUserName, host, port);

        CredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope(host, Integer.parseInt(port)),
                new UsernamePasswordCredentials(cameraUserName, cameraPassword)
        );

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .build()) {

            HttpPost request = new HttpPost(cameraUrl);
            request.setHeader("Content-Type", "application/json");

            // Set JSON payload
            StringEntity entity = new StringEntity(jsonPayload, StandardCharsets.UTF_8);
            request.setEntity(entity);

            HttpResponse response = httpClient.execute(request);
            int statusCode = response.getStatusLine().getStatusCode();

            log.info("POST Response Status Code: {}", statusCode);

            if (statusCode != 200) {
                throw new RuntimeException("Unable to connect to Dahua camera, please check the camera URL, credentials, and payload. Status code: " + statusCode);
            }

            String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            log.info("Dahua service ::postDeviceInfo response: {}", responseBody);

            return responseBody;

        } catch (Exception e) {
            log.error("Exception in postDeviceInfo: ", e);
            throw new RuntimeException("Error in postDeviceInfo", e);
        }
    }


    public ResponseEntity<Object> setNvrTime(String panelSerialNo, String date, String time) throws IOException {

        String responseBody = getDeviceInfo("http://192.168.1.23:90/cgi-bin/global.cgi?action=setCurrentTime&time=" + date + "%" + time, "admin@123", "admin", "192.168.1.23", "90");

        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(responseBody), singletonList(new ApiMessage("NVR time set successfully")), true);
        return new ResponseEntity<>(dto, HttpStatus.OK);

    }


    public ResponseEntity<Object> getPortInfo(String panelSerialNo) throws IOException {
        String responseBody = getDeviceInfo("http://192.168.1.30:80/cgi-bin/storageDevice.cgi?action=factory.getPortInfo", "Admin@123", "admin", "192.168.1.30", "80");
        String[] lines = responseBody.split("\\r?\\n");
        Map<String, String> portInfoMap = new HashMap<>();
        for (String line : lines) {
            System.err.println("Line: " + line);
            String[] keyValue = line.split("=");
            if (keyValue.length == 2) {
                portInfoMap.put(keyValue[0].trim(), keyValue[1].trim());
            }

        }
        System.err.println(responseBody);
        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(portInfoMap), singletonList(new ApiMessage("port info Getting Successfully")), true);
        return new ResponseEntity<>(dto, HttpStatus.OK);

    }


    private static final String RTSP_URL = "rtsp://admin:admin@123@122.166.209.35:554/cam/realmonitor?channel=1&subtype=0";

    public byte[] getLiveStream() throws Exception {
        FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(RTSP_URL);
        grabber.setOption("rtsp_transport", "tcp"); // Force RTSP over TCP
        grabber.setOption("stimeout", "5000000");   // 5 seconds timeout

        try {
            grabber.start();

            Frame frame;
            do {
                frame = grabber.grabImage();
            } while (frame == null); // skip until we get a non-null frame

            OpenCVFrameConverter.ToMat converter = new OpenCVFrameConverter.ToMat();
            Mat mat = converter.convert(frame);

            // Encode the frame to JPEG byte array
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            opencv_imgcodecs.imencode(".jpg", mat, baos.toByteArray());
            grabber.stop();

            return baos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Failed to capture frame from RTSP stream");
        } finally {
            grabber.close();
        }
    }


    public static String bytesToGB(long bytes) {
        double gb = (double) bytes / (1024 * 1024 * 1024);
        return String.format("%.2f GB", gb);
    }


    public String getBoundTime() {
        try {
            // Step 1: Initial login request
            String loginUrl = baseUrl + "/cgi-bin/global.login";
            Map<String, Object> loginStep1 = new HashMap<>();
            loginStep1.put("method", "global.login");
            loginStep1.put("params", Map.of(
                    "userName", "admin",  // Replace with your username
                    "clientType", "Web3.0"
            ));
            loginStep1.put("id", 1);
            loginStep1.put("session", 0);

            // Send Step 1 request to get the session and nonce
            ResponseEntity<Map> step1Response = restTemplate.exchange(loginUrl, HttpMethod.POST,
                    new HttpEntity<>(loginStep1), Map.class);

            if (step1Response.getStatusCode() != HttpStatus.OK) {
                return "Login failed with status: " + step1Response.getStatusCode();
            }

            Map<String, Object> result = (Map<String, Object>) step1Response.getBody();
            Map<String, String> params = (Map<String, String>) result.get("params");

            String random = params.get("random");
            String realm = params.get("realm");
            int session = (int) result.get("session");

            // Step 2: Hash the password for Digest Authentication
            String user = "admin";
            String password = "admin@123"; // Your password
            String ha1 = DigestUtils.md5Hex(user + ":" + realm + ":" + password);
            String finalHash = DigestUtils.md5Hex(ha1 + ":" + random);

            // Step 3: Prepare Digest Authentication Header
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Digest username=\"admin\", realm=\"" + realm + "\", "
                    + "nonce=\"" + random + "\", uri=\"" + loginUrl + "\", response=\"" + finalHash + "\"");

            // Log the Authorization header for debugging
            System.out.println("Authorization Header: " + headers.get("Authorization"));

            // Add additional headers if needed
            headers.set("User-Agent", "Mozilla/5.0");
            headers.set("Accept", "*/*");
            headers.set("Content-Type", "application/json");

            // Step 4: Final login request
            Map<String, Object> loginStep2 = new HashMap<>();
            loginStep2.put("method", "global.login");
            loginStep2.put("params", Map.of(
                    "userName", user,
                    "password", finalHash,
                    "clientType", "Web3.0",
                    "authorityType", "Default"
            ));
            loginStep2.put("id", 2);
            loginStep2.put("session", session);

            // Send Step 2 request with Digest Authentication header
            HttpEntity<Map> entity = new HttpEntity<>(loginStep2, headers);
            ResponseEntity<Map> step2Response = restTemplate.exchange(loginUrl, HttpMethod.POST, entity, Map.class);

            if (step2Response.getStatusCode() != HttpStatus.OK) {
                return "Step 2 login failed with status: " + step2Response.getStatusCode();
            }

            // Now make the getBoundTime request with the session ID
            String timeUrl = baseUrl + "/cgi-bin/api/storage/getBoundTime";
            Map<String, Object> boundRequest = new HashMap<>();
            boundRequest.put("id", 100);
            boundRequest.put("method", "storage.getBoundTime");
            boundRequest.put("params", Map.of("channelList", List.of(0))); // Modify channel as required
            boundRequest.put("session", session);

            HttpEntity<Map> boundEntity = new HttpEntity<>(boundRequest, headers);
            ResponseEntity<String> timeResponse = restTemplate.exchange(timeUrl, HttpMethod.POST, boundEntity, String.class);

            // Return the response from the getBoundTime request
            return timeResponse.getBody();

        } catch (Exception e) {
            e.printStackTrace();
            return "Error occurred: " + e.getMessage();
        }
    }

    public ResponseEntity<Object> createSessionForNVR(String panelSerialNo) throws IOException {

        String responseBody = getDeviceInfo("http://192.168.1.109:80/cgi-bin/mediaFileFind.cgi?action=factory.create", "admin@123", "admin", "192.168.1.109", "80");

        String session = responseBody.split("=")[1];

        System.err.println(responseBody);
        sessionId.put(panelSerialNo, session);


        return new ResponseEntity<>(singletonList(responseBody), HttpStatus.OK);

    }


    public ResponseEntity<Object> getTotalDaysOfRecordingByStorage(String panelSerialNo) throws IOException {

        ResponseEntity<Object> storageInfo = getStorageInfo(panelSerialNo);
        System.err.println("Storage Info: " + storageInfo.getBody());
        JSONObject jsonObject = new JSONObject(Objects.requireNonNull(storageInfo.getBody()));
        JSONObject details = jsonObject.getJSONArray("details").getJSONObject(0);
        JSONObject listInfo = details.getJSONObject("list.info[0]");
        double totalBytes = listInfo.getDouble("totalBytes");
        double usedBytes = listInfo.getDouble("usedBytes");

        System.out.println("Total Bytes: " + totalBytes);

        int totalDays = estimateRecordingDays(
                totalBytes,
                usedBytes,
                3
        );

        ResponseDTO<Object> dto = new ResponseDTO<>(
                singletonList(totalDays),
                singletonList(new ApiMessage("Total days of recording estimated successfully")),
                true
        );

        return new ResponseEntity<>(dto, HttpStatus.OK);
    }


    /**
     * Estimates the total number of recording days.
     *
     * @param totalSpaceGB Total disk space in gigabytes.
     * @param usedSpaceGB  Used disk space in gigabytes.
     * @param channelCount Number of recording channels.
     * @return Estimated total number of recording days.
     */
    public static int estimateRecordingDays(double totalSpaceGB, double usedSpaceGB, int channelCount) {
        System.err.println("Total Space (GB): " + totalSpaceGB);
        System.err.println("Used Space (GB): " + usedSpaceGB);
        System.err.println("Channel Count: " + channelCount);

        if (channelCount <= 0 || usedSpaceGB <= 0 || totalSpaceGB <= 0) {
            throw new IllegalArgumentException("Inputs must be greater than zero.");
        }

        // Assume each camera uses approx 8.67 GB/day
        double estimatedDailyUsagePerCamera = 51.29;

        double totalDailyUsage = estimatedDailyUsagePerCamera * channelCount;

        double estimatedDays = totalSpaceGB / totalDailyUsage;
        System.err.println("Estimated Total Recording Days: " + estimatedDays);

        return (int) Math.floor(estimatedDays);
    }



}














