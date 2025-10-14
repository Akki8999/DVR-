package com.Doritech.Dahua.Controller;

import com.Doritech.Dahua.Entity.NVRConfiguration;
import com.Doritech.Dahua.Service.NvrConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/nvr")
public class NvrConfigurationController {
    @Autowired
    NvrConfigurationService nvrConfigurationService;

    @PostMapping
    public ResponseEntity<Object> saveNvrConfiguration(@RequestBody NVRConfiguration nvrConfiguration) throws Exception {


        return new ResponseEntity<>(nvrConfigurationService.saveNvrConfiguration(nvrConfiguration), HttpStatus.OK);

    }


}
