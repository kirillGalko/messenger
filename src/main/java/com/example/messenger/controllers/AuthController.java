package com.example.messenger.controllers;

import com.example.messenger.dto.LoginDto;
import com.example.messenger.dto.UserDto;
import com.example.messenger.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // возвращает шаблон login.html
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new UserDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(UserDto userDto) {
        userService.createUser(userDto);
        return "redirect:/auth/login?registered";
    }

    @PostMapping("/authenticate")
    public String authenticate(LoginDto loginDto) {
        if (userService.authenticateUser(loginDto)) {
            return "redirect:/chats";
        }
        return "redirect:/auth/login?error";
    }
}
