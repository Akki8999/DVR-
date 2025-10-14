package com.Doritech.Dahua.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StorageDetailDTO {
    // Basic storage info
    private long totalSpaceBytes;
    private long usedSpaceBytes;
    private long freeSpaceBytes;
    
    // Human readable formats
    private String totalSpaceGB;
    private String usedSpaceGB;
    private String freeSpaceGB;
    private String usedPercentage;
    
    // Recording information
    private int totalRecordingDays;
    private int estimatedRemainingDays;
    private Date oldestRecordingDate;
    private Date newestRecordingDate;
    
    // DVR information
    private String dvrModel;
    private String firmwareVersion;
    private int cameraCount;
    private String storageType; // HDD, SSD, etc.
    
    // Status
    private String healthStatus; // Healthy, Warning, Critical
    private boolean isRecording;
    private Date lastUpdateTime;
}