package com.Doritech.Dahua;

import uk.co.caprica.vlcj.factory.MediaPlayerFactory;
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer;
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery;

import javax.swing.*;
import java.awt.*;

public class RtspStreamPlayer {

    public static void main(String[] args) {
        // Set the path to VLC's native libraries (ensure this path is correct)
        System.setProperty("jna.library.path", "/Applications/VLC.app/Contents/MacOS/lib");

        // Try to load libraries manually
        try {
            System.load("/Applications/VLC.app/Contents/MacOS/lib/libvlc.dylib");
            System.load("/Applications/VLC.app/Contents/MacOS/lib/libvlccore.dylib");
            System.out.println("VLC native libraries loaded successfully.");
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Failed to load VLC native libraries. Ensure VLC is installed and the path is correct.");
            e.printStackTrace();
            return;
        }

        // Test VLCJ native discovery
        boolean found = new NativeDiscovery().discover();
        System.out.println("VLC native discovery: " + found);
        if (!found) {
            System.err.println("VLC native libraries not found! Exiting.");
            return;
        }

        // RTSP stream URL
        String rtspUrl = "rtsp://122.166.209.35:90/cam/realmonitor?channel=1&subtype=1";

        // Set up JFrame and Canvas for displaying video
        JFrame frame = new JFrame("RTSP Stream Viewer");
        Canvas videoCanvas = new Canvas();
        videoCanvas.setSize(800, 600);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(videoCanvas);
        frame.pack();
        frame.setVisible(true);

        // Create the media player and start the stream
        MediaPlayerFactory mediaPlayerFactory = new MediaPlayerFactory();
        EmbeddedMediaPlayer mediaPlayer = mediaPlayerFactory.mediaPlayers().newEmbeddedMediaPlayer();
        mediaPlayer.videoSurface().set(mediaPlayerFactory.videoSurfaces().newVideoSurface(videoCanvas));

        // Play the RTSP stream
        mediaPlayer.media().play(rtspUrl);
    }
}
