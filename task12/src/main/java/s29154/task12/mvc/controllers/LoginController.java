package s29154.task12.mvc.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String Login(){
        return "login-form";
    }
    @GetMapping("/logout")
    public String Logout(){
        return "Bye";
    }
}
