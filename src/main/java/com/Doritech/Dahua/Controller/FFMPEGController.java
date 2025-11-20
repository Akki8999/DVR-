package com.Doritech.Dahua.Controller;

import org.springframework.web.bind.annotation.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

@RestController
@RequestMapping("/streamFFMPEG")
public class FFMPEGController {

    private final String baseOutputDir = "src\\main\\resources\\static\\hls/";
    private final Map<String, Process> streamProcesses = new ConcurrentHashMap<>();
    private final Map<String, Thread> monitorThreads = new ConcurrentHashMap<>();

    private final ScheduledExecutorService cleanupExecutor = Executors.newSingleThreadScheduledExecutor();

    public FFMPEGController() {
        // 🧹 Schedule auto-cleanup for old .ts segments every 10 minutes
        cleanupExecutor.scheduleAtFixedRate(this::cleanupOldSegments, 10, 10, TimeUnit.MINUTES);
    }

    // 🧠 Dynamic RTSP URL — you can later fetch from DB
    private String getRtspUrl(String channel) {
        return "rtsp://admin:disppl@12@203.145.171.162:1024/Streaming/Channels/" + channel;
    }

    @GetMapping("/start")
    public String startStream(@RequestParam String channel) {
        try {
            if (streamProcesses.containsKey(channel) && streamProcesses.get(channel).isAlive()) {
                return "⚠ Stream for channel " + channel + " already running.";
            }

            String outputDir = baseOutputDir + channel + "/";
            File dir = new File(outputDir);
            if (!dir.exists() && !dir.mkdirs()) {
                return "❌ Failed to create output directory for channel " + channel;
            }

            String outputFile = "stream.m3u8";
            String rtspUrl = getRtspUrl(channel);

            ProcessBuilder pb = new ProcessBuilder(
            		"C:\\Users\\Aakas\\Downloads\\ffmpeg-8.0-essentials_build\\ffmpeg-8.0-essentials_build\\bin\\ffmpeg.exe",
                    "-rtsp_transport", "tcp",
                    "-fflags", "nobuffer",
                    "-flags", "low_delay",
                    "-probesize", "512000",
                    "-analyzeduration", "1000000",
                    "-use_wallclock_as_timestamps", "1",
                    "-i", rtspUrl,

                    "-vf", "scale=1280:720",
                    "-c:v", "libx264",
                    "-preset", "ultrafast",
                    "-tune", "zerolatency",
                    "-pix_fmt", "yuv420p",
                    "-profile:v", "baseline",
                    "-level", "3.0",
                    "-b:v", "1500k",
                    "-g", "50",
                    "-keyint_min", "50",
                    "-force_key_frames", "expr:gte(t,n_forced*2)",

                    "-c:a", "aac",
                    "-ar", "44100",
                    "-ac", "2",
                    "-b:a", "128k",

                    "-f", "hls",
                    "-hls_time", "2",
                    "-hls_list_size", "10",
                    "-hls_flags", "delete_segments+program_date_time",
                    "-hls_allow_cache", "0",
                    "-hls_segment_filename", outputDir.replace("\\", "/") + "segment_%03d.ts",
                    outputDir.replace("\\", "/") + "stream.m3u8"
            );

            pb.redirectErrorStream(true);
            Process process = pb.start();
            streamProcesses.put(channel, process);

            // Log FFmpeg output
            new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("[FFMPEG-" + channel + "] " + line);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }, "FFMPEG-LOGGER-" + channel).start();

            System.out.println("🚀 Stream started for channel " + channel);
            return "🚀 Stream started for channel " + channel + ". Watch live at /hls/" + channel + "/stream.m3u8";

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Error starting stream for channel " + channel + ": " + e.getMessage();
        }
    }

    @GetMapping("/stop")
    public synchronized String stopStream(@RequestParam String channel) {
        Process process = streamProcesses.get(channel);
        if (process != null && process.isAlive()) {
            process.destroy();
            streamProcesses.remove(channel);

            Thread monitor = monitorThreads.remove(channel);
            if (monitor != null && monitor.isAlive()) monitor.interrupt();

            System.out.println("🛑 Stopped stream for channel " + channel);
            return "🛑 Stream stopped for channel " + channel;
        }
        return "⚠ No active stream for channel " + channel;
    }

    @GetMapping("/status")
    public String streamStatus(@RequestParam String channel) {
        boolean running = streamProcesses.containsKey(channel) && streamProcesses.get(channel).isAlive();
        return running ? "✅ Stream " + channel + " is running."
                : "❌ Stream " + channel + " not active.";
    }

    @GetMapping("/deleteSegment")
    public synchronized String deleteSegment(@RequestParam String channel, @RequestParam String segmentName) {
        File segmentFile = new File(baseOutputDir + channel + "/", segmentName);
        if (segmentFile.exists()) {
            if (segmentFile.delete()) {
                return "✅ Deleted segment " + segmentName + " from channel " + channel;
            } else {
                return "❌ Failed to delete segment: " + segmentName;
            }
        } else {
            return "⚠ Segment not found for channel " + channel;
        }
    }

    // 🧹 Auto cleanup for old segments (older than 10 minutes)
    private void cleanupOldSegments() {
        System.out.println("🧹 Running cleanup for old .ts segments...");
        File baseDir = new File(baseOutputDir);
        if (!baseDir.exists()) return;

        long cutoff = System.currentTimeMillis() - (10 * 60 * 1000); // 10 minutes old
        File[] channelDirs = baseDir.listFiles(File::isDirectory);
        if (channelDirs != null) {
            for (File channelDir : channelDirs) {
                File[] segments = channelDir.listFiles((d, name) -> name.endsWith(".ts"));
                if (segments != null) {
                    for (File seg : segments) {
                        if (seg.lastModified() < cutoff) {
                            seg.delete();
                        }
                    }
                }
            }
        }
    }
}