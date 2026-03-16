package com.example.messenger.controllers;

import com.example.messenger.dto.ChatDto;
import com.example.messenger.dto.MessageDto;
import com.example.messenger.services.impl.ChatService;
import com.example.messenger.services.impl.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;

    /**
     * Отправка сообщения в конкретный чат
     * Клиент отправляет на /app/chat/3
     */
    @MessageMapping("/chat/{chatId}")
    public void sendMessage(@DestinationVariable Integer chatId,
                            @Payload MessageDto messageDto,
                            Principal principal) {

        String username = principal.getName();
        log.info("WebSocket message from user: {} to chat: {}", username, chatId);

        // Устанавливаем createdBy из Principal
        messageDto.setCreatedBy(username);

        // Сохраняем сообщение - передаем username отдельно
        MessageDto savedMessage = messageService.create(messageDto, chatId, username);

        // Отправляем всем участникам чата
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, savedMessage);
    }

    /**
     * Индикатор "пользователь печатает"
     */
    @MessageMapping("/chat/{chatId}/typing")
    public void typing(@DestinationVariable Integer chatId,
                       @Payload String status,
                       Principal principal) {

        messagingTemplate.convertAndSend(
                "/topic/chat/" + chatId + "/typing",
                principal.getName() + ":" + status
        );
    }
}
