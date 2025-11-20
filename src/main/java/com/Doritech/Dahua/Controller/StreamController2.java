package com.Doritech.Dahua.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/stream2")
public class StreamController2 {

    private final String outputBaseDir = "src\\main\\resources\\static\\hls\\";
    private final Map<String, Process> streamProcesses = new ConcurrentHashMap<>();

    /**
     * Start a camera stream dynamically using channel & subtype
     */
    @GetMapping("/start")
    public synchronized String startStream(@RequestParam String channel, @RequestParam String subtype) {
        String cameraKey = channel + "_" + subtype;
        String outputDir = outputBaseDir + cameraKey + "\\";  // separate folder for each camera
        String outputFile = "stream.m3u8";

        String rtspUrl = "rtsp://admin:admin%40123@192.168.1.23:554/cam/realmonitor?channel=" + channel + "&subtype=" + subtype;
        System.out.println("🎥 Starting stream for camera " + cameraKey + " | URL: " + rtspUrl);

        try {
            // Check if camera is already running
            if (streamProcesses.containsKey(cameraKey) && streamProcesses.get(cameraKey).isAlive()) {
                return "⚠️ Stream for camera " + cameraKey + " is already running.";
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
                    "-hls_time", "2",
                    "-hls_flags", "delete_segments+omit_endlist",
                    "-hls_list_size", "10",
                    "-hls_segment_filename", outputDir.replace("\\", "/") + "/stream%03d.ts",
                    outputDir.replace("\\", "/") + "/" + outputFile
            );

            pb.redirectErrorStream(true);
            Process ffmpegProcess = pb.start();

            // Log FFmpeg output
            new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(ffmpegProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("[FFMPEG][" + cameraKey + "] " + line);
                    }
                    System.out.println("❌ FFmpeg exited for camera: " + cameraKey);
                    streamProcesses.remove(cameraKey);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();

            // Store the process in the map
            streamProcesses.put(cameraKey, ffmpegProcess);

            System.out.println("🚀 Stream started for camera " + cameraKey);
            return "🚀 Stream started for camera " + cameraKey + ". Available at /hls/" + cameraKey + "/stream.m3u8";

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Error starting stream for " + cameraKey + ": " + e.getMessage();
        }
    }

    /**
     * Stop a specific camera stream
     */
    @GetMapping("/stop")
    public synchronized String stopStream(@RequestParam String channel, @RequestParam String subtype) {
        String cameraKey = channel + "_" + subtype;

        Process process = streamProcesses.get(cameraKey);
        if (process != null && process.isAlive()) {
            System.out.println("🛑 Stopping FFmpeg for camera " + cameraKey + "...");
            process.destroy();
            streamProcesses.remove(cameraKey);
            return "🛑 Stream stopped successfully for camera " + cameraKey + ".";
        } else {
            return "⚠️ No active stream found for camera " + cameraKey + ".";
        }
    }

    /**
     * Stop all camera streams
     */
    @GetMapping("/stopAll")
    public synchronized String stopAllStreams() {
        streamProcesses.forEach((key, process) -> {
            if (process.isAlive()) {
                process.destroy();
                System.out.println("🛑 Stopped camera: " + key);
            }
        });
        streamProcesses.clear();
        return "🛑 All camera streams stopped successfully.";
    }

    /**
     * Check status of all streams
     */
    @GetMapping("/status")
    public String streamStatus() {
        if (streamProcesses.isEmpty()) {
            return "❌ No active streams.";
        }

        StringBuilder status = new StringBuilder("📡 Active streams:\n");
        streamProcesses.forEach((key, process) -> {
            status.append(" - ").append(key)
                  .append(process.isAlive() ? " ✅ running\n" : " ❌ stopped\n");
        });

        return status.toString();
    }

    /**
     * Delete a segment from specific camera folder
     */
    @GetMapping("/deleteSegment")
    public synchronized String deleteSegment(@RequestParam String channel,
                                             @RequestParam String subtype,
                                             @RequestParam String segmentName) {
        String cameraKey = channel + "_" + subtype;
        String segmentPath = outputBaseDir + cameraKey + "\\" + segmentName;

        File segmentFile = new File(segmentPath);
        if (segmentFile.exists()) {
            if (segmentFile.delete()) {
                return "✅ Deleted segment: " + segmentName + " for camera " + cameraKey;
            } else {
                return "❌ Failed to delete segment: " + segmentName + " for camera " + cameraKey;
            }
        } else {
            return "⚠️ Segment not found for camera " + cameraKey;
        }
    }
}