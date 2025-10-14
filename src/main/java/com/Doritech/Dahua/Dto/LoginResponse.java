package com.Doritech.Dahua.Dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String Userid;
    private String accountStatus;
    private String lastLogin;


}