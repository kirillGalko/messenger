package com.example.messenger.services.impl;

import com.example.messenger.dto.MessageDto;
import com.example.messenger.exceptions.NotFoundException;
import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;
import com.example.messenger.repositories.ChatRepository;
import com.example.messenger.repositories.MessageRepository;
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
public class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;
    @Mock
    private ChatRepository chatRepository;
    @InjectMocks
    private MessageService messageService;

    private Message sampleMessage;
    private Chat sampleChat;

    private static final int MESSAGE_ID = 1;
    private static final String MESSAGE_CONTENT = "Message 1";
    private static final String MESSAGE_CREATOR = "User 1";
    private static final LocalDateTime MESSAGE_CREATION_DATE = LocalDateTime.now();


    private static final int CHAT_ID = 1;
    private static final String CHAT_OWNER = "User 1";
    private static final String CHAT_PARTNER = "User 2";
    private static final LocalDateTime CHAT_CREATION_DATE = LocalDateTime.now();
    private static final LocalDateTime CHAT_LAST_MESSAGE_DATE = LocalDateTime.now();
    private static final List<Message> CHAT_MESSAGES_LIST = List.of();

    @BeforeEach
    private void setup() {
        sampleMessage = new Message();
        sampleMessage.setId(MESSAGE_ID);
        sampleMessage.setContent(MESSAGE_CONTENT);
        sampleMessage.setCreatedBy(MESSAGE_CREATOR);
        sampleMessage.setCreatedOn(MESSAGE_CREATION_DATE);

        sampleChat = new Chat();
        sampleChat.setId(CHAT_ID);
        sampleChat.setOwner(CHAT_OWNER);
        sampleChat.setPartner(CHAT_PARTNER);
        sampleChat.setCreatedOn(CHAT_CREATION_DATE);
        sampleChat.setLastMessageDate(CHAT_LAST_MESSAGE_DATE);
        sampleChat.setMessageList(CHAT_MESSAGES_LIST);

        sampleMessage.setChat(sampleChat);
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
    @DisplayName("Test get message by id")
    public void testGetById() {
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(sampleMessage));
        MessageDto messageDto = messageService.getById(MESSAGE_ID);
        assertThat(messageDto.getId()).isEqualTo(MESSAGE_ID);
        assertThat(messageDto.getContent()).isEqualTo(MESSAGE_CONTENT);
        assertThat(messageDto.getCreatedBy()).isEqualTo(MESSAGE_CREATOR);
        assertThat(messageDto.getCreatedOn()).isEqualTo(MESSAGE_CREATION_DATE);

        verify(messageRepository, times(1)).findById(MESSAGE_ID);
    }

    @Test
    @DisplayName("Test get message by id when message does not exist")
    public void testGetByIdThrowsException() {
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> messageService.getById(MESSAGE_ID))
                .withMessage("Сообщение не найдено");
    }

    @Test
    @DisplayName("Test get all messages")
    public void testGetAll() {
        List<Message> messageList = new ArrayList<>();
        messageList.add(sampleMessage);
        when(messageRepository.findAll()).thenReturn(messageList);
        List<MessageDto> result = messageService.getAll();
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);

        MessageDto firstMessage = result.get(0);
        assertThat(firstMessage.getId()).isEqualTo(MESSAGE_ID);
        assertThat(firstMessage.getContent()).isEqualTo(MESSAGE_CONTENT);
        assertThat(firstMessage.getCreatedBy()).isEqualTo(MESSAGE_CREATOR);
        assertThat(firstMessage.getCreatedOn()).isEqualTo(MESSAGE_CREATION_DATE);

        verify(messageRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test get messages by chat id")
    public void testGetMessagesByChatId() {
        List<Message> messageList = new ArrayList<>();
        messageList.add(sampleMessage);
        when(messageRepository.getMessagesByChatId(sampleChat.getId())).thenReturn(messageList);
        List<MessageDto> result = messageService.getMessagesByChatId(sampleChat.getId());
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);

        MessageDto firstMessage = result.get(0);
        assertThat(firstMessage.getId()).isEqualTo(MESSAGE_ID);
        assertThat(firstMessage.getContent()).isEqualTo(MESSAGE_CONTENT);
        assertThat(firstMessage.getCreatedBy()).isEqualTo(MESSAGE_CREATOR);
        assertThat(firstMessage.getCreatedOn()).isEqualTo(MESSAGE_CREATION_DATE);

        verify(messageRepository, times(1)).getMessagesByChatId(sampleChat.getId());
    }

    @Test
    @DisplayName("Test create new message")
    public void create() {
        withAuthenticatedUser(MESSAGE_CREATOR);
        when(chatRepository.findById(sampleChat.getId())).thenReturn(Optional.of(sampleChat));
        when(messageRepository.save(any(Message.class))).thenReturn(sampleMessage);
        MessageDto messageDto = new MessageDto();
        messageDto.setContent(MESSAGE_CONTENT);
        MessageDto result = messageService.create(messageDto, sampleChat.getId());
        verify(messageRepository, times(1)).save(any(Message.class));
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo(MESSAGE_CONTENT);
    }

    @Test
    @DisplayName("Test create message when chat does not exist")
    public void createThrowsChatNotFoundException() {
        withAuthenticatedUser(MESSAGE_CREATOR);
        when(chatRepository.findById(999)).thenReturn(Optional.empty());
        MessageDto messageDto = new MessageDto();
        messageDto.setContent(MESSAGE_CONTENT);
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> messageService.create(messageDto, 999))
                .withMessage("Чат не найден");
    }

    @Test
    @DisplayName("Test delete message")
    public void delete() {
        withAuthenticatedUser(MESSAGE_CREATOR);
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(sampleMessage));
        messageService.deleteById(MESSAGE_ID);
        verify(messageRepository, times(1)).delete(sampleMessage);
    }

    @Test
    @DisplayName("Test delete message when message does not exist")
    public void testDeleteMessageThrowsNotFoundException() {
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> messageService.deleteById(MESSAGE_ID))
                .withMessage("Сообщение не найдено");
    }

    @Test
    @DisplayName("Test delete message when message does not exist")
    public void testDeleteMessageThrowsIllegalArgumentException() {
        withAuthenticatedUser("User 2");
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(sampleMessage));
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> messageService.deleteById(MESSAGE_ID))
                .withMessage("Нельзя удалить чужое сообщение");
    }


}
