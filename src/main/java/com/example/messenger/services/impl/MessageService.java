package com.example.messenger.services.impl;

import com.example.messenger.dto.MessageDto;
import com.example.messenger.exceptions.IncorrectUserException;
import com.example.messenger.exceptions.NotFoundException;
import com.example.messenger.mappers.MessageMapper;
import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;
import com.example.messenger.repositories.ChatRepository;
import com.example.messenger.repositories.MessageRepository;
import com.example.messenger.services.MyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;

    /**
     * Method for getting message data by id
     * @param id - id of the message record in database
     * @return message record from database mapped to data transfer object
     */
    public MessageDto getById(Integer id) {
        log.info("Get message with id {}", id);
        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Сообщение не найдено"));
        return MessageMapper.mapMessageToDto(message);
    }

    /**
     * Method for getting list of messages from database
     * @return list of messages mapped to data transfer object
     */
    public List<MessageDto> getAll() {
        log.info("Get all messages");
        List<Message> messageList = messageRepository.findAll();
        return messageList
                .stream()
                .map(MessageMapper::mapMessageToDto)
                .toList();
    }

    /**
     * Method for getting list of messages for specific chat
     * @param chatId id of the chat to get the list of messages for
     * @return list of messages mapped to data transfer object
     */
    public List<MessageDto> getMessagesByChatId(Integer chatId) {
        log.info("Get messages for chat {}", chatId);
        return messageRepository.getMessagesByChatId(chatId)
                .stream()
                .map(MessageMapper::mapMessageToDto)
                .toList();
    }

    public void create(MessageDto item) {

    }

    /**
     * Method for creating new message in chat
     * @param item - data transfer object of message
     * @param chatId - id of the chat to put the message to
     * @param username - username of the message creator
     * @return data transfer object of the message
     */
    @Transactional
    public MessageDto create(MessageDto item, Integer chatId, String username) {
        log.info("Create new message in chat {} by user {}", chatId, username);

        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new NotFoundException("Чат не найден"));

        log.info("Chat owner: {}, chat partner: {}", chat.getOwner(), chat.getPartner());

        if (!chat.getOwner().equals(username) && !chat.getPartner().equals(username)) {
            log.error("User {} is not participant of chat {}", username, chatId);
            throw new IncorrectUserException("Вы не являетесь участником этого чата");
        }

        Message message = new Message();
        message.setContent(item.getContent());
        message.setCreatedOn(LocalDateTime.now());
        message.setCreatedBy(username);
        message.setChat(chat);

        chat.setLastMessageDate(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);
        chatRepository.save(chat);

        log.info("Message created with id {}", savedMessage.getId());
        return MessageMapper.mapMessageToDto(savedMessage);
    }

    /**
     * Method for creating new message
     * @param item - data transfer object of message
     * @param chatId - id of the chat to put the message to
     * @return data transfer object of the message
     */
    @Transactional
    public MessageDto create(MessageDto item, Integer chatId) {
        log.info("Create new message");
        String currentUser = getCurrentUsername();
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new NotFoundException("Чат не найден"));
        log.info(chat.getOwner());
        log.info(chat.getPartner());
        log.info(currentUser);
        if (!chat.getOwner().equals(currentUser) && !chat.getPartner().equals(currentUser)) {
            throw new IncorrectUserException("Вы не являетесь участником этого чата");
        }
        Message message = MessageMapper.mapMessageDtoToEntity(item);
        message.setCreatedOn(LocalDateTime.now());
        message.setCreatedBy(currentUser);
        chat.setLastMessageDate(LocalDateTime.now());
        message.setChat(chat);
        Message savedMessage = messageRepository.save(message);
        chatRepository.save(chat);
        log.info("Message created with id {}", savedMessage.getId());
        return MessageMapper.mapMessageToDto(savedMessage);
    }

    /**
     * Method for deleting message
     * @param id - id of the message to be deleted
     */
    @Transactional
    public void deleteById(Integer id) {
        log.info("Delete message with id {}", id);
        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Сообщение не найдено"));

        // Проверяем, что текущий пользователь - автор сообщения
        String currentUser = getCurrentUsername();
        if (!message.getCreatedBy().equals(currentUser)) {
            throw new IllegalArgumentException("Нельзя удалить чужое сообщение");
        }

        messageRepository.delete(message);
        log.info("Message deleted successfully");
    }

    /**
     * Method for getting username of the current user
     * @return username of the current user
     */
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
