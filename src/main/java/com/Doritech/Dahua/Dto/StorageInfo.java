package com.Doritech.Dahua.Dto;

import lombok.Data;

import java.util.Date;
@Data
public class StorageInfo {


    private int totalRecordingDays;
    private long usedSpace;
    private long freeSpace;
    private long totalSpace;
    private Date lastUpdated;
    private String dvrModel;
    private String status;
}


