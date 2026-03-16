package com.example.messenger.services.impl;

import com.example.messenger.dto.ChatDto;
import com.example.messenger.dto.UserDto;
import com.example.messenger.exceptions.NotFoundException;
import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;
import com.example.messenger.model.Sex;
import com.example.messenger.model.User;
import com.example.messenger.repositories.ChatRepository;
import com.example.messenger.repositories.UserRepository;
import org.hibernate.boot.model.naming.IllegalIdentifierException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTest {

    @Mock
    private ChatRepository chatRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ChatService chatService;

    private Chat sampleChat;

    private static final int CHAT_ID = 1;
    private static final String CHAT_OWNER = "User 1";
    private static final String CHAT_PARTNER = "User 2";
    private static final LocalDateTime CHAT_CREATION_DATE = LocalDateTime.now();
    private static final LocalDateTime CHAT_LAST_MESSAGE_DATE = LocalDateTime.now();
    private static final List<Message> CHAT_MESSAGES_LIST = List.of();

    @BeforeEach
    private void setup() {
        sampleChat = new Chat();
        sampleChat.setId(CHAT_ID);
        sampleChat.setOwner(CHAT_OWNER);
        sampleChat.setPartner(CHAT_PARTNER);
        sampleChat.setCreatedOn(CHAT_CREATION_DATE);
        sampleChat.setLastMessageDate(CHAT_LAST_MESSAGE_DATE);
        sampleChat.setMessageList(CHAT_MESSAGES_LIST);
    }

    private void withAuthenticatedUser(String username) {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn(username);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(authentication.isAuthenticated()).thenReturn(true);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void tearDown() {
        // Очищаем контекст после каждого теста
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test get chat by id")
    public void testGetById() {
        when(chatRepository.findById(CHAT_ID)).thenReturn(Optional.of(sampleChat));
        ChatDto chatDto = chatService.getById(CHAT_ID);
        assertThat(chatDto.getId()).isEqualTo(CHAT_ID);
        assertThat(chatDto.getOwner()).isEqualTo(CHAT_OWNER);
        assertThat(chatDto.getPartner()).isEqualTo(CHAT_PARTNER);
        assertThat(chatDto.getCreatedOn()).isEqualTo(CHAT_CREATION_DATE);
        assertThat(chatDto.getLastMessageDate()).isEqualTo(CHAT_LAST_MESSAGE_DATE);
        assertThat(chatDto.getMessageList()).isEqualTo(CHAT_MESSAGES_LIST);
        verify(chatRepository, times(1)).findById(CHAT_ID);
    }

    @Test
    @DisplayName("Test get chat by id when chat does not exist")
    public void testGetByIdTheosException() {
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> chatService.getById(CHAT_ID))
                .withMessage("Чат не найден");
    }

    @Test
    @DisplayName("Test get all chats")
    public void testGetAll() {
        List<Chat> chatList = new ArrayList<>();
        chatList.add(sampleChat);
        when(chatRepository.findAll()).thenReturn(chatList);
        List<ChatDto> result = chatService.getAll();
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);

        ChatDto firstChat = result.get(0);
        assertThat(firstChat.getId()).isEqualTo(CHAT_ID);
        assertThat(firstChat.getOwner()).isEqualTo(CHAT_OWNER);
        assertThat(firstChat.getPartner()).isEqualTo(CHAT_PARTNER);
        assertThat(firstChat.getCreatedOn()).isEqualTo(CHAT_CREATION_DATE);
        assertThat(firstChat.getLastMessageDate()).isEqualTo(CHAT_LAST_MESSAGE_DATE);
        assertThat(firstChat.getMessageList()).isEqualTo(CHAT_MESSAGES_LIST);

        verify(chatRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test get chats by user")
    public void testGetChatsByUser() {
        List<Chat> chatList = new ArrayList<>();
        chatList.add(sampleChat);
        when(chatRepository.getChatsByUser(CHAT_OWNER)).thenReturn(chatList);
        List<ChatDto> result = chatService.getChatsByUser(CHAT_OWNER);
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);

        ChatDto firstChat = result.get(0);
        assertThat(firstChat.getId()).isEqualTo(CHAT_ID);
        assertThat(firstChat.getOwner()).isEqualTo(CHAT_OWNER);
        assertThat(firstChat.getPartner()).isEqualTo(CHAT_PARTNER);
        assertThat(firstChat.getCreatedOn()).isEqualTo(CHAT_CREATION_DATE);
        assertThat(firstChat.getLastMessageDate()).isEqualTo(CHAT_LAST_MESSAGE_DATE);
        assertThat(firstChat.getMessageList()).isEqualTo(CHAT_MESSAGES_LIST);

        verify(chatRepository, times(1)).getChatsByUser(CHAT_OWNER);
    }

    @Test
    @DisplayName("Test create new chat")
    public void testCreate() {
        withAuthenticatedUser(CHAT_OWNER);
        ChatDto chatDto = new ChatDto();
        chatService.create(chatDto, CHAT_PARTNER);
        verify(chatRepository, times(1)).save(any(Chat.class));
    }

    @Test
    @DisplayName("Test delete chat")
    public void testDelete() {
        withAuthenticatedUser(CHAT_OWNER);
        when(chatRepository.findById(CHAT_ID)).thenReturn(Optional.of(sampleChat));
        chatService.deleteById(CHAT_ID);
        verify(chatRepository, times(1)).delete(sampleChat);
    }

    @Test
    @DisplayName("Test delete chat when chat does not exist")
    public void testDeleteThrowsNotFoundException() {
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> chatService.deleteById(CHAT_ID))
                .withMessage("Чат не найден");
    }

    @Test
    @DisplayName("Test delete chat when user is not equal to chat owner")
    public void testDeleteThrowsIlligalArgumentException() {
        withAuthenticatedUser("USER 1");
        when(chatRepository.findById(CHAT_ID)).thenReturn(Optional.of(sampleChat));
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> chatService.deleteById(CHAT_ID))
                .withMessage("Нельзя удалить чужой чат");
    }

    @Test
    @DisplayName("Test get users list")
    public void testGetUsersList() {
        List<User> usersList = new ArrayList<>();
        User user = new User();
        user.setId(1);
        user.setUserName("user 1");
        user.setFirstName("Firstname");
        user.setLastName("Lastname");
        user.setRegistrationDate(LocalDateTime.now());
        user.setSex(Sex.MALE);
        user.setPassword("666");
        user.setEmail("test@mail.ru");
        user.setRoles(List.of());
        user.setDeletionIndicator(false);

        usersList.add(user);

        when(userRepository.findByUserNameOrFirstNameOrLastName("Firstname")).thenReturn(usersList);
        List<UserDto> result = chatService.getUsersList("Firstname");
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);

        UserDto firstUser = result.get(0);
        assertThat(firstUser.getId()).isEqualTo(1);
        assertThat(firstUser.getUserName()).isEqualTo("user 1");
        assertThat(firstUser.getFirstName()).isEqualTo("Firstname");
        assertThat(firstUser.getLastName()).isEqualTo("Lastname");

        verify(userRepository, times(1)).findByUserNameOrFirstNameOrLastName("Firstname");
    }

    @Test
    @DisplayName("Test get users list when no users found")
    public void testGetUsersListThrowsNotFoundException() {
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> chatService.getUsersList(CHAT_PARTNER))
                .withMessage("Пользователи не найдены");
    }
}
