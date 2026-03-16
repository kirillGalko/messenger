package com.example.messenger.controllers;

import com.example.messenger.dto.ChatDto;
import com.example.messenger.dto.MessageDto;
import com.example.messenger.exceptions.IncorrectUserException;
import com.example.messenger.exceptions.NotFoundException;
import com.example.messenger.services.impl.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Message Controller", description = "Получение списка сообшений чата, создание и удалений сообщений")
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/{id}")
    @Operation(summary = "Get message by id", description = "Получение информации о сообщениий по идентификатору")
    public MessageDto getMessageById(
            @PathVariable(name = "id") @Parameter(description = "Идентификатор сообщения") Integer id) {
        return messageService.getById(id);
    }

    @GetMapping()
    @Operation(summary = "Get all messages", description = "Получение списка всех сообщений")
    public List<MessageDto> getAllMessages() {
        return messageService.getAll();
    }

    @GetMapping("/chat/{chatId}")
    @Operation(summary = "Get messages by chat", description = "Получение списка сообщений чата")
    public List<MessageDto> getMessagesByChatId(
            @PathVariable(name = "chatId") @Parameter(description = "Идентификатор чата") Integer chatId) {
        return messageService.getMessagesByChatId(chatId);
    }

    @PostMapping()
    @Operation(summary = "Create new message", description = "Создание нового сообщения")
    public MessageDto createMessage(@RequestBody @Parameter(description = "Объект сообщения") MessageDto messageDto,
                                    @RequestParam(name = "chatId") @Parameter(description = "Идентификатор чата") Integer chatId) {
        return messageService.create(messageDto, chatId);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete message", description = "Удаление сообщения")
    public void deleteMessage(
            @PathVariable(name = "id") @Parameter(description = "Идентификатор сообщения") Integer id) {
        messageService.deleteById(id);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleException(NotFoundException e) {
        log.error(e.getMessage());
        return "Error: " + e.getMessage();
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleException(IncorrectUserException e) {
        log.error(e.getMessage());
        return "Error: " + e.getMessage();
    }
}
