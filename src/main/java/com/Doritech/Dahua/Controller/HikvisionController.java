package com.Doritech.Dahua.Controller;

import com.Doritech.Dahua.Dto.RecordingDatesResponse;
import com.Doritech.Dahua.Service.HikvisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("Hikvision/api")
public class HikvisionController {

    @Autowired
    private HikvisionService hikvisionService;

    @GetMapping("/getAlltotalDaysOfRecording")
    public RecordingDatesResponse searchRecordings() {
        String host = "203.145.171.162";
        String port = "88";
        String cameraUserName = "admin";
        String cameraPassword = "disppl@12";


        List<String> channels = List.of("1", "2", "3");

        // Call the service
        return hikvisionService.searchRecordings(host, port, cameraUserName, cameraPassword,channels,"","");


    }



    @GetMapping("/getAlltotalDaysOfRecordingByChannel")
    public ResponseEntity<Object> getTotalDaysOfRecordingByChannel() {
        String host = "203.145.171.162";
        String port = "88";
        String cameraUserName = "admin";
        String cameraPassword = "disppl@12";


        List<String> channels = List.of("1", "2", "3");

        // Call the service
        return hikvisionService.getTotalDaysByChannel(host, port, cameraUserName, cameraPassword,"1");


    }


}
