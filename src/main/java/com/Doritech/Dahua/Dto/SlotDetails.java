package com.Doritech.Dahua.Dto;

import lombok.Data;

@Data
public class SlotDetails {
    private String name;
    private String state;
    private String healthDataFlag;
    private double totalBytes = 0;
    private double usedBytes = 0;
    private String usagePercentage;

    public void addToTotalBytes(double val) { this.totalBytes += val; }
    public void addToUsedBytes(double val) { this.usedBytes += val; }

    // Getters/setters...
}
