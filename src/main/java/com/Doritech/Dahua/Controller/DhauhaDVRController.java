package com.Doritech.Dahua.Controller;

import com.Doritech.Dahua.Dto.StorageInfo;
import com.Doritech.Dahua.Service.DhauhaDVRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dhauha-dvr")
public class DhauhaDVRController {
    
    @Autowired
    private DhauhaDVRService dvrService;
    
    @GetMapping("/recording-days")
    public Map<String, Object> getRecordingDays() {
        int days = dvrService.getRecordingDays();
        StorageInfo storage = dvrService.getStorageInfo();
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalRecordingDays", days);
        response.put("usedSpaceGB", storage.getUsedSpace() / (1024 * 1024 * 1024));
        response.put("freeSpaceGB", storage.getFreeSpace() / (1024 * 1024 * 1024));
        response.put("totalSpaceGB", storage.getTotalSpace() / (1024 * 1024 * 1024));
        response.put("dvrModel", "Dhauha DVR/NVR");
        
        return response;
    }
    
    @GetMapping("/storage")
    public StorageInfo getStorageInfo() {
        return dvrService.getStorageInfo();
    }
}