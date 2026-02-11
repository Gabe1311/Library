package s29154.task12.mvc.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import s29154.task12.mvc.entities.user.User;
import s29154.task12.mvc.entities.user.UserRole;
import s29154.task12.mvc.entities.user.repository.UserRoleRepository;
import s29154.task12.mvc.entities.user.service.UserService;

import java.util.*;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final UserRoleRepository userRoleRepository;
    @Autowired
    public AdminController(UserService userService, UserRoleRepository userRoleRepository) {
        this.userService = userService;
        this.userRoleRepository = userRoleRepository;
    }
    @GetMapping("/home")
    public String home(){
        return "admin-homepage";
    }


    @GetMapping("/users")
    public String usersList(Model model) {
        List<User> users = userService.findAll();
        Map<Long, UserRole> highestRoles = new HashMap<>();
        for (User user : users) {
            user.getRoles().stream()
                    .min(Comparator.comparingLong(UserRole::getId))
                    .ifPresent(role -> highestRoles.put(user.getId(), role));
        }

        model.addAttribute("users", users);
        model.addAttribute("highestRoles", highestRoles);

        return "admin-users";
    }

    @GetMapping("/users/{id}")
    public String userDetails(@PathVariable Long id, Model model) {
        User user = userService.findById(id);


        List<UserRole> allRoles = (List<UserRole>) userRoleRepository.findAll();
        List<UserRole> availableRoles = allRoles.stream()
                .filter(role -> !user.getRoles().contains(role))
                .toList();

        model.addAttribute("user", user);
        model.addAttribute("allRoles", availableRoles); // use availableRoles for the dropdown
        return "admin-user-details";
    }


    @PostMapping("/users/{id}/assign-role")
    public String assignRole(@PathVariable Long id,
                             @RequestParam("roleId") Long roleId,
                             RedirectAttributes redirectAttributes) {

        User user = userService.findById(id);
        Optional<UserRole> role = userRoleRepository.findById(roleId);

        if (user != null && role.isPresent()) {
            if (!user.getRoles().contains(role.get())) {
                user = userService.assignRole(user, role.get().getName());
                userService.save(user);
            }
        }

        return "redirect:/admin/users/" + id;
    }
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {

        User user = userService.findById(id);

        if (user == null) {
            return "redirect:/admin/users";
        }
        userService.deleteById(id);

        return "redirect:/admin/users";
    }




}
