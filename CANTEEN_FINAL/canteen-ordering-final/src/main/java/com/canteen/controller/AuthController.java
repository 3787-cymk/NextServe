package com.canteen.controller;

import com.canteen.model.User;
import com.canteen.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) { this.userService = userService; }

    @GetMapping({"/","/login"})
    public String login() { return "login"; }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@ModelAttribute User user, Model model) {
        if(userService.findByUsername(user.getUsername())!=null) {
            model.addAttribute("error","Username taken"); return "register";
        }
        userService.register(user);
        return "redirect:/login";
    }
}
