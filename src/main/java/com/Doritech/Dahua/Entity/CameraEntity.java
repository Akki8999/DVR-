package com.Doritech.Dahua.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "camera_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CameraEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "camera_ip", nullable = false, length = 100)
    private String cameraIp;


    @Column(name = "camera_userName", nullable = false, length = 100)
    private String cameraUserName;

    @Column(name = "camera_password", nullable = false, length = 100)
    private String cameraPassword;

    @Column(name = "camera_port", nullable = false, length = 10)
    private String cameraPort;

    @Column(name = "rtsp_url", nullable = false, length = 255)
    private String rtspUrl;

    @Column(name = "panel_serial_no", nullable = false, length = 100)
    private String panelSerialNo;
}
