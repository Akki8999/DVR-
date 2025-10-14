package com.Doritech.Dahua.Dto;

import lombok.Data;

import java.util.List;
@Data
public class CameraChannelCount {
    private String connectCamera;
    private String totalCamera;
    private String disconnectCamera;
    private List<CameraChannelDetails> cameraChannelDetails;
}
