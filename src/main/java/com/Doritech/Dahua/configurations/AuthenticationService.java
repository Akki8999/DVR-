package com.Doritech.Dahua.configurations;


import com.Doritech.Dahua.Dto.LoginUserDto;
import com.Doritech.Dahua.Dto.RegisterUserDto;
import com.Doritech.Dahua.Entity.User;
import com.Doritech.Dahua.Entity.UserRoles;
import com.Doritech.Dahua.GenericException.GenericException;
import com.Doritech.Dahua.Repository.UserRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static com.Doritech.Dahua.Constant.Constant.INCORRECT_PASSWORD;
import static com.Doritech.Dahua.Constant.Constant.TOKEN_MISSING;

@Log4j2
@Service
public class AuthenticationService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    public AuthenticationService(UserRepository userRepository, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User signup(RegisterUserDto input) {

        userRepository.save(signupUser(input));


        return null;
    }
    private User signupUser(RegisterUserDto input) {
/*

        User user = new User();
        UserRoles userRoles = new UserRoles();
        //log.info("User registration started for email: {}", input.getEmail());

        String encodedPassword = passwordEncoder.encode(input.getPassword());
        log.info("Encoded password: {}", encodedPassword);

        user.setEmailId(input.getEmail());
        user.setPassword(encodedPassword);

        user.setName(input.getName());
        user.setPhoneNumber(input.getPhoneNumber());
        user.setAddress(input.getAddress());

        log.info("AuthenticationService::signupUser()::User registration completed for email: {}", input.getEmail());

        userRoles.setRole(input.getRole());
        userRoles.setUser(user);

        user.setUserRoles(userRoles);
*/


        return null;
    }
    public User authenticate(LoginUserDto input) throws GenericException {





          log.info("AuthenticationService::authenticate()::User authentication started for mobile: {}", input.getPhoneNumber());

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(input.getPhoneNumber(), input.getPassword())
            );
        } catch (Exception e) {
            throw new GenericException("Invalid mobile number or password.");
        }

        // Set the authentication in the SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Print the authenticated principal
        Object principal = authentication.getPrincipal();
        log.info("Authenticated Principal: {}", principal);

        return userRepository.findByPhoneNumber(input.getPhoneNumber())
                .orElseThrow(() -> new GenericException("User not found with mobile: " + input.getPhoneNumber()));
    }


    public boolean updatePassword(String emailId, String oldPassword, String newPassword) throws GenericException {

        User user = userRepository.findByEmailId(emailId).orElseThrow(() -> new GenericException(TOKEN_MISSING.toString()));
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new GenericException(INCORRECT_PASSWORD.toString());
        }
        String hashedNewPassword = passwordEncoder.encode(newPassword);
        user.setPassword(hashedNewPassword);

        userRepository.save(user);
        return true;

    }


}