package com.Doritech.Dahua.Service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class PasswordManagementService {
    public ResponseEntity<Object> generateAndSendOtp(String emailId) {
       return null;
    }

    public ResponseEntity<Object> changeUserPassword(String password) {
        return null;
    }

    public ResponseEntity<Object> getverifyOtp(String emailId, String otp) {
        return null;
    }

    public ResponseEntity<Object> getRestPassword(String emailId, String password) {
        return null;
    }
}
