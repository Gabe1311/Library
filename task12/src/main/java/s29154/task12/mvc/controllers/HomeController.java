package s29154.task12.mvc.controllers;
import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class HomeController {

    @GetMapping("/")
    public String Home(){
        return "index";
    }
}
