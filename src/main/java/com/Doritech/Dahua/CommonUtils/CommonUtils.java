package com.Doritech.Dahua.CommonUtils;

import com.Doritech.Dahua.Constant.Constants;
import com.Doritech.Dahua.GenericException.GenericException;
import com.Doritech.Dahua.configurations.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@AllArgsConstructor
public class CommonUtils {
    private JwtService jwtService;

    public String getCurrentUserId() throws GenericException {
        final String authHeader = getCurrentHttpRequest().getHeader(Constants.AUTHORIZATION);
        if (authHeader == null) {
            throw new GenericException("JWT Token Is Missing in Headers");
        }
        final String jwt = authHeader.substring(7);
        return (String) jwtService.extractAllClaims(jwt).get("mobile",String.class);

    }


    public static HttpServletRequest getCurrentHttpRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            return attributes.getRequest();
        } else {
            throw new IllegalStateException("No current request found in RequestContextHolder");
        }
    }
}
