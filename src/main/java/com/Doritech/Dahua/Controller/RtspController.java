package com.Doritech.Dahua.Controller;

import org.opencv.core.MatOfByte;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgcodecs.Imgcodecs.*;
import org.opencv.imgcodecs.*;
import java.io.ByteArrayOutputStream;

@RestController
public class RtspController {
    private static final String RTSP_URL = "rtsp://admin:admmin@123@192.168.1.10:554/Streaming/Channels/101";

    @GetMapping(value = "/stream", produces = "multipart/x-mixed-replace;boundary=frame")
    public ResponseEntity<?> stream() {
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("multipart/x-mixed-replace;boundary=frame"))
                .body((org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody) outputStream -> {
                    VideoCapture capture = new VideoCapture(RTSP_URL);
                    Mat frame = new Mat();
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    while (capture.read(frame)) {
                        baos.reset();
                        byte[] imageBytes = null;
                        try {
                            imageBytes = matToJpegBytes(frame);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                        outputStream.write(("--frame\r\nContent-Type: image/jpeg\r\n\r\n").getBytes());
                        outputStream.write(imageBytes);
                        outputStream.write("\r\n".getBytes());
                        outputStream.flush();
                        try {
                            Thread.sleep(100); // ~10 fps
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    capture.release();
                });
    }

    private byte[] matToJpegBytes(Mat frame) throws Exception {
        MatOfByte mob = new MatOfByte();
        Imgcodecs.imencode(".jpg", frame, mob);
        return mob.toArray();

    }











}