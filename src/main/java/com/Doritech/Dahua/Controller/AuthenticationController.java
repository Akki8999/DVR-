package com.Doritech.Dahua.Controller;


import com.Doritech.Dahua.Dto.*;
import com.Doritech.Dahua.Entity.User;
import com.Doritech.Dahua.GenericException.GenericException;
import com.Doritech.Dahua.Repository.UserRepository;
import com.Doritech.Dahua.Service.PasswordManagementService;
import com.Doritech.Dahua.configurations.AuthenticationService;
import com.Doritech.Dahua.configurations.JwtService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;

import static java.util.Collections.singletonList;

@RequestMapping("/api/auth")
@RestController
@AllArgsConstructor
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    private final PasswordManagementService passwordManagementService;

    private final UserRepository userRepository;
    private final JwtService jwtService;

    @PostMapping("/signup")
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterUserDto registerUserDto) {
        User registeredUser = authenticationService.signup(registerUserDto);

        ResponseDTO<Object> dto = new ResponseDTO<Object>(null, Collections.singletonList(new ApiMessage("signup successfully")), true);


        return new  ResponseEntity <Object>(dto,HttpStatus.OK);
    }





    @PostMapping("/login")
    public ResponseEntity<Object> authenticate(@Valid @RequestBody LoginUserDto loginUserDto) throws GenericException {

        User authenticatedUser = authenticationService.authenticate(loginUserDto);

        String jwtToken = jwtService.generateToken(authenticatedUser);

        System.out.println("jwtToken: " + jwtToken);
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwtToken);
        loginResponse.setLastLogin(String.valueOf(authenticatedUser.getLastLogin()));
        ResponseDTO<Object> dto = new ResponseDTO<Object>(singletonList(loginResponse), Collections.singletonList(new ApiMessage("Login successfully")), true);
        authenticatedUser.setLastLogin(LocalDate.now().atStartOfDay());
        userRepository.save(authenticatedUser);
        return new ResponseEntity<Object>(dto, HttpStatus.OK);
    }

    @PostMapping("/upatePassword")
    public ResponseEntity<Object> updatePassword(@RequestParam String uccCode, @RequestParam String oldPassword, @RequestParam String newPassword) throws GenericException {

        boolean isUpdated = authenticationService.updatePassword(uccCode, oldPassword, newPassword);

        ResponseDTO<Object> dto = new ResponseDTO<>(singletonList(isUpdated), singletonList(new ApiMessage("PasswordUpdate Succesfully")), true);
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }


    @GetMapping("/getCurrentUSerDetails")
    public ResponseEntity<Object> getCurrentUserDetails() {


        return null;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Object> sendOtpToEmail(@RequestParam String emailId) throws GenericException {
        return passwordManagementService.generateAndSendOtp(emailId);
    }


    @PostMapping("/changePassword")
    public ResponseEntity<Object> changePassword(@RequestParam String password) throws GenericException{
        return passwordManagementService.changeUserPassword(password);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<Object> verifyOtp(@RequestParam String emailId, @RequestParam String otp) throws GenericException {
        return passwordManagementService.getverifyOtp(emailId, otp);
    }


    @PostMapping("/reset-password")
    public ResponseEntity<Object> getResetPassword(@RequestParam String emailId, @RequestParam String password) throws GenericException {
        return passwordManagementService.getRestPassword(emailId, password);
    }







}