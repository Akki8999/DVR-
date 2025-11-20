package com.Doritech.Dahua.Controller;

import com.Doritech.Dahua.Service.CPPlusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
@RequestMapping ("/api/v1/cpplus")
@RestController
public class CpPluseController {
@Autowired

CPPlusService cpPluse;

    @GetMapping("/storage")
    public String getStorageInfo() throws IOException {
        return cpPluse.getDeviceInfo();
    }




    @GetMapping("/time")
    public ResponseEntity<Object> getTime() throws IOException {
        return cpPluse.fetchNvrTime("sdsd");
    }



    @GetMapping("/settime")
    public ResponseEntity<Object> setTime() throws IOException {
        return cpPluse.setTime("sdsd","2025-01-26","15:45:20");

    }



}
