package com.Doritech.Dahua.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.*;

@RestController
@RequestMapping("/stream")
public class StreamController {

//    private final String outputDir = new File("hls/").getAbsolutePath();
  //  private final String outputDir = "src\\main\\resources\\static\\hls\\";
    private final String outputDir = System.getProperty("user.dir") + File.separator + "static" + File.separator + "hls" + File.separator;

    private final String outputFile = "stream.m3u8";
    private Process ffmpegProcess;
    private Thread monitorThread;

    //private final String rtspUrl = "rtsp://admin:admin%40123@192.168.1.23:554/cam/realmonitor?channel=2&subtype=0";

    @GetMapping("/start")
    public synchronized String startStream(@RequestParam String channel , @RequestParam String subtype) {
    	
    	System.out.println("Channel: " + channel + ", Subtype: " + subtype);
    	String rtspUrl = "rtsp://admin:admin%40123@192.168.1.23:554/cam/realmonitor?channel="+channel+"&subtype="+subtype;
    	
        try {
            if (ffmpegProcess != null && ffmpegProcess.isAlive()) {
                return "⚠️ Stream already running. Stop it before starting again.";
            }

            File dir = new File(outputDir);
            if (!dir.exists() && !dir.mkdirs()) {
                return "❌ Failed to create output directory: " + outputDir;
            }

            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg",
                    "-rtsp_transport", "tcp",
                    "-i", rtspUrl,
                    "-c:v", "libx264",
                    "-preset", "veryfast",
                    "-tune", "zerolatency",
                    "-f", "hls",
                    "-hls_time", "2",                       // segment duration in seconds
                    "-hls_flags", "delete_segments+omit_endlist",
                    "-hls_list_size", "10",
                    "-hls_segment_filename", outputDir.replace("\\", "/") + "/stream%03d.ts",
                    outputDir.replace("\\", "/") + "/stream.m3u8"
            );

            pb.redirectErrorStream(true);
            ffmpegProcess = pb.start();

            // Log FFmpeg output
            new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(ffmpegProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("[FFMPEG] " + line);
                    }
                    System.out.println("❌ FFmpeg process exited.");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }, "FFmpeg-Logger").start();

            // Monitor FFmpeg and restart if it stops
            monitorThread = new Thread(() -> {
                try {
                    while (true) {
                        Thread.sleep(5000);
                        if (ffmpegProcess == null || !ffmpegProcess.isAlive()) {
                            System.out.println("⚠️ FFmpeg stopped. Restarting...");
                            startStream(channel, subtype);
                            break;
                        }
                    }
                } catch (InterruptedException ignored) {
                }
            }, "FFmpeg-Monitor");
            monitorThread.setDaemon(true);
            monitorThread.start();

            System.out.println("🚀 Stream started successfully!");
            return "🚀 Stream started. Available at /hls/" + outputFile;

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Error starting stream: " + e.getMessage();
        }
    }

    @GetMapping("/stop")
    public synchronized String stopStream() {
        try {
            if (ffmpegProcess != null && ffmpegProcess.isAlive()) {
                System.out.println("🛑 Stopping FFmpeg...");
                ffmpegProcess.destroy();
                ffmpegProcess.waitFor();
                ffmpegProcess = null;

                if (monitorThread != null && monitorThread.isAlive()) {
                    monitorThread.interrupt();
                    monitorThread = null;
                }

                return "🛑 Stream stopped successfully.";
            } else {
                return "⚠️ No active stream to stop.";
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
            return "❌ Error stopping stream: " + e.getMessage();
        }
    }

    @GetMapping("/status")
    public String streamStatus() {
        boolean running = ffmpegProcess != null && ffmpegProcess.isAlive();
        return running ? "✅ Stream is running." : "❌ Stream not active.";
    }
    

    @GetMapping("/deleteSegment")
    public synchronized String deleteSegment(@RequestParam String segmentName) {

        File segmentFile = new File(outputDir, segmentName);
        if (segmentFile.exists()) {
            if (segmentFile.delete()) {
               // logger.info("Deleted segment: " + segmentName);
                return "✅ Segment deleted: " + segmentName;
            } else {
               // logger.warning("Failed to delete segment: " + segmentName);
                return "❌ Failed to delete segment: " + segmentName;
            }
        } else {
            return "⚠️ Segment does not exist: " + segmentName;
        }
    }

}