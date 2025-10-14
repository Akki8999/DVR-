package com.Doritech.Dahua.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "nvr_configuration")
public class NVRConfiguration {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;
    private String panelSerialNo;
    private String cameraUrl;
    private String cameraUserName;
    private String cameraPassword;
    private String host;
    private String port;


}
