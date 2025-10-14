package com.Doritech.Dahua.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table
@Data
public class NvrDetails {

@Id
@GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
private Long id;
private String panelSerialNo;
private String  serialNumber;
    private String deviceType;
    private String processor;
    private String updateSerial;
    private String softwareInfo;
    private String hardwareVersion;
    private String vendorInfo;
    private String nvrName;
    private String nvrTime;
    private String nvrType;
    private String nvrVersion;
}
