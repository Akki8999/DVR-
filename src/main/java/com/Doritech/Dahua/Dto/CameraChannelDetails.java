package com.Doritech.Dahua.Dto;

import lombok.Data;

import java.util.Objects;
@Data
public class CameraChannelDetails {
    private String id;
    private boolean enabled;
    private String ipAddress;
    private String name;
    private String mac;
    private String deviceType;
    private String channelName;
    private String serialNo;
    private boolean connected;
    private String vendor;
    private String cameraName;
    // Getters and setters here...

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CameraChannelDetails)) return false;
        CameraChannelDetails that = (CameraChannelDetails) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
