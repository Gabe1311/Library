package s29154.task12.mvc.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import s29154.task12.mvc.entities.book.service.BookService;
import s29154.task12.mvc.entities.publisher.service.PublisherService;
import s29154.task12.mvc.entities.user.dto.UserRegistrationDTO;
import s29154.task12.mvc.entities.user.service.UserService;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final UserService userService;
    private final PublisherService publisherService;
    private final BookService bookService;

    public RegistrationController(UserService userService, PublisherService publisherService, BookService bookService) {
        this.userService = userService;
        this.publisherService = publisherService;
        this.bookService = bookService;
    }

    @GetMapping("/reader")
    public String showReaderForm(Model model) {
        model.addAttribute("user", new UserRegistrationDTO());
        return "register-reader";
    }

    @PostMapping("/reader")
    public String registerReader(@ModelAttribute("user") UserRegistrationDTO dto) {
        userService.registerUser(dto, "READER");
        return "redirect:/login?registered";
    }

    @GetMapping("/publisher")
    public String showPublisherForm(Model model) {
        model.addAttribute("user", new UserRegistrationDTO());
        return "register-publisher";
    }

    @PostMapping("/publisher")
    public String registerPublisher(@ModelAttribute("user") UserRegistrationDTO dto) {
        System.out.println(dto.getPublisher());
        userService.registerUser(dto, "PUBLISHER");
        return "redirect:/login?registered";
    }
}

