package com.example.messenger.controllers;

import com.example.messenger.dto.ChatDto;
import com.example.messenger.dto.MessageDto;
import com.example.messenger.services.impl.ChatService;
import com.example.messenger.services.impl.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
@Slf4j
public class ChatPageController {
    private final ChatService chatService;
    private final MessageService messageService;

    @GetMapping("/chats")
    public String chatsPage(Model model) {
        try {
            // Добавляем текущего пользователя в модель
            String currentUsername = getCurrentUsername();
            model.addAttribute("currentUser", currentUsername);

            // Добавляем список чатов текущего пользователя
            model.addAttribute("chats", chatService.getCurrentUserChats());
            model.addAttribute("currentChat", null);

            log.info("Current user: {}", currentUsername);
        } catch (Exception e) {
            log.error("Error loading chats: {}", e.getMessage());
            model.addAttribute("chats", null);
            model.addAttribute("currentChat", null);
            model.addAttribute("currentUser", "Гость");
            model.addAttribute("error", "Не удалось загрузить чаты");
        }
        return "chats";
    }

    @GetMapping("/chat/{id}")
    public String chatPage(@PathVariable Integer id, Model model) {
        try {
            String currentUsername = getCurrentUsername();
            ChatDto currentChat = chatService.getById(id);

            // Проверяем, что текущий пользователь является участником чата
            if (!currentChat.getOwner().equals(currentUsername) &&
                    !currentChat.getPartner().equals(currentUsername)) {
                return "redirect:/chats";
            }

            // Загружаем сообщения для этого чата
            List<MessageDto> messages = messageService.getMessagesByChatId(id);
            currentChat.setMessageList(messages); // Устанавливаем сообщения в чат

            model.addAttribute("currentUser", currentUsername);
            model.addAttribute("chats", chatService.getCurrentUserChats());
            model.addAttribute("currentChat", currentChat);

        } catch (Exception e) {
            log.error("Error loading chat {}: {}", id, e.getMessage());
            return "redirect:/chats";
        }
        return "chats";
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails) {
                return ((UserDetails) principal).getUsername();
            } else {
                return principal.toString();
            }
        }
        return "Гость";
    }
}
