package com.example.messenger.controllers;

import com.example.messenger.dto.ChatDto;
import com.example.messenger.dto.UserDto;
import com.example.messenger.exceptions.NotFoundException;
import com.example.messenger.services.impl.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chat Controller", description = " Получение списка чатов, создание и удаление чатов")
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/my")
    @Operation(summary = "Get user's chats", description = "Получение списка чатов пользователя")
    public ResponseEntity<List<ChatDto>> getMyChats() {
        return ResponseEntity.ok(chatService.getCurrentUserChats());
    }

    @GetMapping("/users")
    @Operation(summary = "Get users list by name", description = "Получение списка пользователей по имени")
    public ResponseEntity<List<UserDto>> getUsersList(
            @RequestParam(name = "name") @Parameter(description = "Имя пользователя") String name) {
        return ResponseEntity.ok(chatService.getUsersList(name));
    }

    @PostMapping
    @Operation(summary = "Create new chat", description = "Создание нового чата")
    public ResponseEntity<?> createChat(
            @RequestParam @Parameter(description = "Имя партнера") String partner) {
        try {
            chatService.create(new ChatDto(), partner);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete chat", description = "Удаление чата")
    public ResponseEntity<?> deleteChat(
            @PathVariable(name = "id") @Parameter(description = "Идентификатор чата") Integer id) {
        try {
            chatService.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
