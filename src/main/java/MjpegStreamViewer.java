import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Authenticator;
import java.net.HttpURLConnection;
import java.net.PasswordAuthentication;
import java.net.URL;
import java.util.Base64;

public class    MjpegStreamViewer extends JFrame {

    private JLabel imageLabel;

    public MjpegStreamViewer() {
        setTitle("MJPEG Stream Viewer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        imageLabel = new JLabel();
        add(imageLabel, BorderLayout.CENTER);

        setSize(640, 480);
        setVisible(true);
    }

    public void startStream(String streamUrl, String username, String password) {
        // Allow MD5 for digest authentication (needed for older IP cameras)
        System.setProperty("http.auth.digest.reEnabledAlgorithms", "MD5");

        // Set the global authenticator
        Authenticator.setDefault(new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password.toCharArray());
            }
        });

        new Thread(() -> {
            try {
                URL url = new URL(streamUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                // Set Basic Auth manually
                String basicAuth = "Basic " + Base64.getEncoder()
                        .encodeToString((username + ":" + password).getBytes());
                connection.setRequestProperty("Authorization", basicAuth);
                connection.setRequestProperty("User-Agent", "MJPEG Viewer");
                connection.setReadTimeout(15000);
                connection.setConnectTimeout(10000);
                connection.connect();

                InputStream inputStream = connection.getInputStream();
                BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);

                ByteArrayOutputStream imageBuffer = new ByteArrayOutputStream();
                int prev = 0;
                int cur;

                while ((cur = bufferedInputStream.read()) >= 0) {
                    // Detect JPEG start (0xFFD8) and end (0xFFD9)
                    if (prev == 0xFF && cur == 0xD8) {
                        // Start of JPEG
                        imageBuffer.reset();
                        imageBuffer.write(prev);
                    }

                    if (imageBuffer.size() > 0) {
                        imageBuffer.write(cur);
                        if (prev == 0xFF && cur == 0xD9) {
                            // End of JPEG
                            byte[] imageBytes = imageBuffer.toByteArray();
                            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));

                            if (image != null) {
                                ImageIcon icon = new ImageIcon(image);
                                imageLabel.setIcon(icon);
                                imageLabel.repaint();
                            }
                        }
                    }
                    prev = cur;
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Failed to connect to stream.\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MjpegStreamViewer viewer = new MjpegStreamViewer();

            // Replace with your IP camera stream and credentials
            String streamUrl = "http://122.166.209.35:90/cgi-bin/mjpg/video.cgi?channel=1&subtype=0";
            String username = "admin";
            String password = "admin@123";

            viewer.startStream(streamUrl, username, password);
        });
    }
}
