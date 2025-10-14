package com.Doritech.Dahua;

import uk.co.caprica.vlcj.factory.MediaPlayerFactory;
import uk.co.caprica.vlcj.player.base.MediaPlayer;
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter;
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer;

public class RtspPlayback {

    public static void main(String[] args) {
        // Playback parameters
        String serverIp = "http://122.166.209.35:90";
        int port = 90;
        int channel = 1;
        String startTime = "2012_09_15_12_37_05";
        String endTime = "2012_09_25_18_34_14";

        // Construct RTSP playback URL
        String rtspUrl = String.format("rtsp://%s:%d/cam/playback?channel=%d&starttime=%s&endtime=%s",
                serverIp, port, channel, startTime, endTime);

        // Print for verification
        System.out.println("Connecting to: " + rtspUrl);

        // Setup VLCJ media player
        MediaPlayerFactory mediaPlayerFactory = new MediaPlayerFactory();
        EmbeddedMediaPlayer mediaPlayer = mediaPlayerFactory.mediaPlayers().newEmbeddedMediaPlayer();

        // Add basic listener
        mediaPlayer.events().addMediaPlayerEventListener(new MediaPlayerEventAdapter() {
            @Override
            public void playing(MediaPlayer mediaPlayer) {
                System.out.println("Playback started.");
            }

            @Override
            public void finished(MediaPlayer mediaPlayer) {
                System.out.println("Playback finished.");
            }

            @Override
            public void error(MediaPlayer mediaPlayer) {
                System.out.println("Error occurred.");
            }
        });

        // Play the RTSP stream
        mediaPlayer.media().play(rtspUrl);
    }
}
