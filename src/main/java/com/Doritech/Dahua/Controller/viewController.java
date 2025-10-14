package com.Doritech.Dahua.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class viewController{
    @GetMapping("/home")
    public String homePage(){
        return "homepage";
    }
}
