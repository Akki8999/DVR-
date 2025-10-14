package com.Doritech.Dahua.Service;

import com.Doritech.Dahua.Dto.ApiMessage;
import com.Doritech.Dahua.Dto.ResponseDTO;
import com.Doritech.Dahua.Entity.NVRConfiguration;
import com.Doritech.Dahua.Repository.NvrConfigurationRepo;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;


@Log4j2
@Service

public class NvrConfigurationService {
    @Autowired
    NvrConfigurationRepo nvrConfigurationRepo;
    public Object saveNvrConfiguration(NVRConfiguration nvrConfiguration) {
        log.info("NVR Configuration: {}", nvrConfiguration);
        nvrConfigurationRepo.save(nvrConfiguration);
        return  new ResponseDTO<>(null,Collections.singletonList(new ApiMessage("NVR Configuration saved successfully")), true);

    }
}
