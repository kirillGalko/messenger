package com.example.messenger.controllers;

import com.example.messenger.dto.UserDto;
import com.example.messenger.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
@Slf4j
public class ProfilePageController {

    private final UserService userService;

    @GetMapping
    public String profilePage(Model model) {
        try {
            UserDto currentUser = userService.getCurrentUser();
            model.addAttribute("user", currentUser);
            return "profile";
        } catch (Exception e) {
            log.error("Error loading profile: {}", e.getMessage());
            return "redirect:/chats";
        }
    }
}
