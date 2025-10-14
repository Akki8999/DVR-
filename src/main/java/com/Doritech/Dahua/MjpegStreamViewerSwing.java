package com.Doritech.Dahua;

import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.regex.*;
import javax.imageio.ImageIO;

public class MjpegStreamViewerSwing {
    private static final String CAMERA_URL = "http://122.166.209.35:90/cgi-bin/mjpg/video.cgi?channel=1&subtype=0";
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin@123";
    private static final String BOUNDARY_PATTERN = "--([a-zA-Z0-9]+)";  // Boundary detection regex pattern

    public static void main(String[] args) {
        // Set up the frame to display the video stream
        JFrame frame = new JFrame("MJPEG Stream Viewer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setVisible(true);

        // Create a JLabel to display the frames
        JLabel label = new JLabel();
        frame.getContentPane().add(label, BorderLayout.CENTER);

        // Set up the HTTP client with credentials
        BasicCredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope("192.168.1.23", 90),
                new UsernamePasswordCredentials(USERNAME, PASSWORD.toCharArray())
        );

        try (CloseableHttpClient httpclient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .setConnectionManager(new PoolingHttpClientConnectionManager())
                .build()) {

            HttpGet httpGet = new HttpGet(CAMERA_URL);
            System.out.println("Sending request to " + CAMERA_URL);

            // Start the MJPEG stream
            httpclient.execute(httpGet, response -> {
                int statusCode = response.getCode();
                System.out.println("Response Code: " + statusCode);

                if (statusCode == 401) {
                    System.out.println("Unauthorized: Invalid username or password.");
                } else if (statusCode >= 200 && statusCode < 300) {
                    System.out.println("Connected successfully, streaming data...");

                    InputStream content = response.getEntity().getContent();
                    BufferedInputStream bufferedInputStream = new BufferedInputStream(content);

                    // Reading the stream byte by byte
                    byte[] boundaryBuffer = new byte[1024];
                    int byteRead;
                    StringBuilder currentBoundary = new StringBuilder();
                    boolean readingFrame = false;
                    ByteArrayOutputStream frameDataBuffer = new ByteArrayOutputStream();

                    while ((byteRead = bufferedInputStream.read()) != -1) {
                        char byteChar = (char) byteRead;

                        // Build boundary string
                        currentBoundary.append(byteChar);

                        // Match the boundary using regex
                        Pattern boundaryPattern = Pattern.compile(BOUNDARY_PATTERN);
                        Matcher matcher = boundaryPattern.matcher(currentBoundary.toString());

                        if (matcher.find()) {
                            // We've encountered the start of a new boundary. Reset frameDataBuffer.
                            if (readingFrame) {
                                processFrame(frameDataBuffer.toByteArray(), label); // Process the previous frame
                                frameDataBuffer.reset();
                            }
                            readingFrame = false; // Frame reading not yet started

                            // Reset boundary buffer after a valid boundary
                            currentBoundary.setLength(0);
                        }

                        // Check for JPEG start (start of frame)
                        if (byteRead == 0xFF) {
                            byteRead = bufferedInputStream.read();
                            if (byteRead == 0xD8) {  // 0xD8 is the start of a JPEG frame
                                readingFrame = true;
                                frameDataBuffer.reset();
                                frameDataBuffer.write(0xFF);
                                frameDataBuffer.write(0xD8);
                            }
                        }

                        // If we're in a frame, collect the data
                        if (readingFrame) {
                            frameDataBuffer.write(byteRead);

                            // Check for JPEG end (0xFF 0xD9)
                            if (byteRead == 0xFF) {
                                byteRead = bufferedInputStream.read();
                                if (byteRead == 0xD9) {
                                    frameDataBuffer.write(0xFF);
                                    frameDataBuffer.write(0xD9);
                                    readingFrame = false; // End frame

                                    // Process the current complete frame
                                    processFrame(frameDataBuffer.toByteArray(), label);
                                    frameDataBuffer.reset();
                                }
                            }
                        }
                    }

                    // Consume the entity to release resources
                    EntityUtils.consume(response.getEntity());
                } else {
                    System.out.println("Unexpected response status: " + statusCode);
                }
                return null;
            });

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Method to process and display the frame
    private static void processFrame(byte[] frameData, JLabel label) {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(frameData)) {
            BufferedImage frameImage = ImageIO.read(bais);
            if (frameImage != null) {
                SwingUtilities.invokeLater(() -> {
                    ImageIcon icon = new ImageIcon(frameImage);
                    label.setIcon(icon);  // Update the JLabel with the new frame
                    label.repaint();  // Repaint the JLabel to refresh UI
                });
            }
        } catch (IOException e) {
            System.out.println("Error processing frame: " + e.getMessage());
        }
    }
}
