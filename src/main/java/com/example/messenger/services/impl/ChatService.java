package com.example.messenger.services.impl;

import com.example.messenger.dto.ChatDto;
import com.example.messenger.dto.UserDto;
import com.example.messenger.exceptions.NotFoundException;
import com.example.messenger.mappers.ChatMapper;
import com.example.messenger.mappers.UserMapper;
import com.example.messenger.model.Chat;
import com.example.messenger.model.User;
import com.example.messenger.repositories.ChatRepository;
import com.example.messenger.repositories.UserRepository;
import com.example.messenger.services.MyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatRepository chatRepository;
    private final UserRepository userRepository;

    private String currentUser = getCurrentUsername();

    /**
     * Method for getting chat data by id
     * @param id - id of the chat record in database
     * @return chat record from database mapped to data transfer object
     */
    public ChatDto getById(Integer id) {
        log.info("Get chat with id {}", id);
        Chat chat = chatRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Чат не найден"));
        return ChatMapper.mapChatToDto(chat);
    }

    /**
     * Method for getting the list of all chats from database
     * @return list of chats from database mapped to data transfer object
     */
    public List<ChatDto> getAll() {
        log.info("Get all chats");
        List<Chat> chatList = chatRepository.findAll();
        return chatList
                .stream()
                .map(ChatMapper::mapChatToDto)
                .toList();
    }

    /**
     * Method for getting list of chats for specific user
     * @param user - username of the person for whom list of chats need to be extracted
     * @return list of chats from database mapped to data transfer object
     */
    public List<ChatDto> getChatsByUser(String user) {
        return chatRepository.getChatsByUser(user)
                .stream()
                .map(ChatMapper::mapChatToDto)
                .toList();
    }

    /**
     * Method for getting list of chats for current user
     * @return list of chats from database mapped to data transfer object
     */
    public List<ChatDto> getCurrentUserChats() {
        String currentUser = getCurrentUsername();
        return getChatsByUser(currentUser);
    }

    /**
     * Method for creating new chat
     * @param item - data transfer object of chat
     * @param partner - username of the chat partner
     */
    public void create(ChatDto item, String partner) {
        log.info("Create new chat with partner: {}", partner);
        String currentUser = getCurrentUsername();

        // Проверяем, не существует ли уже чат между этими пользователями
        if (chatRepository.existsByOwnerAndPartner(currentUser, partner) ||
                chatRepository.existsByOwnerAndPartner(partner, currentUser)) {
            throw new IllegalArgumentException("Чат с этим пользователем уже существует");
        }

        Chat chat = new Chat();
        chat.setOwner(currentUser);
        chat.setPartner(partner);
        chat.setCreatedOn(LocalDateTime.now());
        chat.setLastMessageDate(LocalDateTime.now());
        chat.setMessageList(List.of());
        chatRepository.save(chat);
        log.info("Chat created with id: {}", chat.getId());
    }

    public void update(Integer id, ChatDto item) {

    }

    /**
     * Method foe deleting chat
     * @param id - id of the chat to be deleted
     */
    public void deleteById(Integer id) {
        log.info("Delete chat with id {}", id);
        Chat chat = chatRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Чат не найден"));

        // Проверяем, что текущий пользователь - владелец чата
        String currentUser = getCurrentUsername();
        if (!chat.getOwner().equals(currentUser)) {
            throw new IllegalArgumentException("Нельзя удалить чужой чат");
        }

        chatRepository.delete(chat);
        log.info("Chat deleted successfully");
    }

    /**
     * Method for getting list of users. Used for user search
     * @param name - name of the person for search
     * @return list of users from database mapped to data transfer object
     */
    public List<UserDto> getUsersList(String name) {
        List<User> usersList = userRepository.findByUserNameOrFirstNameOrLastName(name);
        if(usersList.isEmpty()) {
            throw new NotFoundException("Пользователи не найдены");
        }
        return usersList
                .stream()
                .map(UserMapper::mapUserToDto)
                .toList();
    }

    /**
     * Method for getting current username
     * @return username of the current user
     */
    public String getCurrentUsername() {
        // Get authentication from security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return null; // or throw exception
        }

        // The principal can be different types
        Object principal = authentication.getPrincipal();

        return ((UserDetails) principal).getUsername();
    }
}
