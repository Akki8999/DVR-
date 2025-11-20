package com.Doritech.Dahua.Service;

import com.Doritech.Dahua.Dto.ApiMessage;
import com.Doritech.Dahua.Dto.RecordingDatesResponse;
import com.Doritech.Dahua.Dto.ResponseDTO;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HikvisionService {

    private static final Logger log = LoggerFactory.getLogger(HikvisionService.class);


    public RecordingDatesResponse searchRecordings(String host, String port, String cameraUserName, String cameraPassword, List<String> channels, String startTime, String endTime) {

        Set<String> allUniqueDates = new TreeSet<>();

        for (String channel : channels) {
            try {
                String url = "http://" + host + ":" + port + "/ISAPI/ContentMgmt/search";

                String xmlBody = String.format("""
                        <?xml version="1.0" encoding="utf-8"?>
                        <CMSearchDescription>
                          <searchID>997D3390-3AAD-4E5D-98DD-260616E8199B</searchID>
                            <trackList>
                                <trackID>%s</trackID>
                            </trackList>
                            <timeSpanList>
                                <timeSpan>
                                    <startTime>2020-07-10T00:00:00Z</startTime>
                                    <endTime>%s</endTime>
                                </timeSpan>
                            </timeSpanList>
                            <maxResults>500</maxResults>
                            <searchResultPostion>0</searchResultPostion>
                            <metadataList>
                                <metadataDescriptor>//recordType.meta.std-cgi.com</metadataDescriptor>
                            </metadataList>
                        </CMSearchDescription>
                        """, channel + "01", getCurrentDate());

                log.info("HikvisionService :: Sending request to {}, channel: {}, XML Body: {}", url, channel, xmlBody);

                BasicCredentialsProvider credsProvider = new BasicCredentialsProvider();
                credsProvider.setCredentials(new AuthScope(host, Integer.parseInt(port)), new UsernamePasswordCredentials(cameraUserName, cameraPassword.toCharArray()));

                try (CloseableHttpClient httpClient = HttpClients.custom().setDefaultCredentialsProvider(credsProvider).build()) {

                    HttpPost request = new HttpPost(url);
                    request.setHeader("Content-Type", "application/xml");
                    request.setEntity(new StringEntity(xmlBody, ContentType.APPLICATION_XML));

                    try (CloseableHttpResponse response = httpClient.execute(request)) {
                        int statusCode = response.getCode();
                        log.info("Received HTTP Status {} for channel {}", statusCode, channel);

                        if (statusCode == 200 && response.getEntity() != null) {
                            String xmlResponse = new String(response.getEntity().getContent().readAllBytes());
                            log.debug("HikvisionService :: Response XML for channel {}: {}", channel, xmlResponse);

                            Set<String> dates = extractRecordingDates(xmlResponse);
                            allUniqueDates.addAll(dates);

                        } else {
                            log.warn("Channel {} returned HTTP {}", channel, statusCode);
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Error fetching recordings for channel {}", channel, e);
            }
        }

        RecordingDatesResponse result = new RecordingDatesResponse(allUniqueDates, allUniqueDates.size());
        log.info("Total unique recording dates across all channels: {} -> {}", result.getTotalDays(), result.getUniqueRecordingDates());
        return result;
    }

    public ResponseEntity<Object> getTotalDaysByChannel(String host, String port, String cameraUserName, String cameraPassword, String channel

    ) {
        Set<String> uniqueDates = new TreeSet<>();

        try {
            String url = "http://" + host + ":" + port + "/ISAPI/ContentMgmt/search";

            // XML body with the specific channel
            String xmlBody = String.format("""
                    <?xml version="1.0" encoding="utf-8"?>
                    <CMSearchDescription>
                       <searchID>997D3390-3AAD-4E5D-98DD-260616E8199B</searchID>
                        <trackList>
                            <trackID>%s</trackID>
                        </trackList>
                        <timeSpanList>
                            <timeSpan>
                              <startTime>2020-07-10T00:00:00Z</startTime>
                                <endTime>%s</endTime>
                            </timeSpan>
                        </timeSpanList>
                        <maxResults>500</maxResults>
                        <searchResultPostion>0</searchResultPostion>
                        <metadataList>
                            <metadataDescriptor>//recordType.meta.std-cgi.com</metadataDescriptor>
                        </metadataList>
                    </CMSearchDescription>
               """, channel + "01", getCurrentDate());

            log.info("HikvisionService :: Sending request to {}, channel: {}, XML Body: {}", url, channel, xmlBody);

            // Basic auth
            BasicCredentialsProvider credsProvider = new BasicCredentialsProvider();
            credsProvider.setCredentials(new AuthScope(host, Integer.parseInt(port)), new UsernamePasswordCredentials(cameraUserName, cameraPassword.toCharArray()));

            // Execute HTTP POST
            try (CloseableHttpClient httpClient = HttpClients.custom().setDefaultCredentialsProvider(credsProvider).build()) {

                HttpPost request = new HttpPost(url);
                request.setHeader("Content-Type", "application/xml");
                request.setEntity(new StringEntity(xmlBody, ContentType.APPLICATION_XML));

                try (CloseableHttpResponse response = httpClient.execute(request)) {
                    int statusCode = response.getCode();
                    log.info("Received HTTP Status {} for channel {}", statusCode, channel);

                    if (statusCode == 200 && response.getEntity() != null) {
                        String xmlResponse = new String(response.getEntity().getContent().readAllBytes());
                        log.debug("HikvisionService :: Response XML for channel {}: {}", channel, xmlResponse);

                        // Parse XML and get unique dates
                        uniqueDates = extractRecordingDates(xmlResponse);
                    } else {
                        log.warn("Channel {} returned HTTP {}", channel, statusCode);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error fetching recordings for channel {}", channel, e);
        }

        RecordingDatesResponse result = new RecordingDatesResponse(uniqueDates, uniqueDates.size());
        log.info("Channel {} :: Total unique recording days: {} -> {}", channel, result.getTotalDays(), result.getUniqueRecordingDates());
        return new ResponseEntity<>(
                new ResponseDTO<>(
                        Collections.singletonList(result),
                        Collections.singletonList(new ApiMessage(" ")),
                        true
                ),
                HttpStatus.OK
        );
    }


    private Set<String> extractRecordingDates(String xmlResponse) {
        Set<String> uniqueDates = new TreeSet<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlResponse)));

            NodeList matchList = doc.getElementsByTagName("searchMatchItem");
            for (int i = 0; i < matchList.getLength(); i++) {
                Element item = (Element) matchList.item(i);
                String startTime = item.getElementsByTagName("startTime").item(0).getTextContent();
                if (startTime != null && startTime.length() >= 10) {
                    String date = startTime.substring(0, 10); // Extract "YYYY-MM-DD"
                    uniqueDates.add(date);
                }
            }
        } catch (Exception e) {
            log.error("Error parsing recording XML response", e);
        }

        return uniqueDates;
    }


    public String getCurrentDate() {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        System.out.println(currentDate.format(formatter));

        return currentDate.format(formatter);

    }
}