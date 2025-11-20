package com.Doritech.Dahua;

import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MultiRtspRecorder {

    // Worker class for each recording task
    static class RtspRecorder implements Runnable {
        private final String rtspUrl;
        private final String outputFile;

        RtspRecorder(String rtspUrl, String outputFile) {
            this.rtspUrl = rtspUrl;
            this.outputFile = outputFile;
        }

        @Override
        public void run() {
            try {
                // Build the ffmpeg command
                String[] command = {
                    "ffmpeg",
                    "-rtsp_transport", "tcp",
                    "-i", rtspUrl,
                    "-acodec", "copy",
                    "-vcodec", "copy",
                    outputFile
                };

                System.out.println("Starting recording for: " + rtspUrl);
                ProcessBuilder pb = new ProcessBuilder(command);
                pb.redirectErrorStream(true);
                Process process = pb.start();

                // Capture FFmpeg output
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("[" + outputFile + "] " + line);
                    }
                }

                int exitCode = process.waitFor();
                System.out.println("Recording finished for " + outputFile + " (exit " + exitCode + ")");

            } catch (Exception e) {
                System.err.println("Error recording " + outputFile + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Main program
    public static void main(String[] args) {
        // Use a thread pool (limit concurrent recordings)
        ExecutorService executor = Executors.newFixedThreadPool(4);

        // Example RTSP URLs (use your real ones)
        String baseRtsp = "rtsp://admin:disppl%4012@203.145.171.162:554/Streaming/Channels/101";

        // Create 3 recording tasks (each with its own file)
        for (int i = 1; i <= 3; i++) {
            String outputFile = "record_" + i + ".mp4";
            executor.submit(new RtspRecorder(baseRtsp, outputFile));
        }

        executor.shutdown();
    }
}
