package com.example.messenger;

import com.example.messenger.dto.ChatDto;
import com.example.messenger.dto.MessageDto;
import com.example.messenger.model.*;
import com.example.messenger.repositories.ChatRepository;
import com.example.messenger.repositories.MessageRepository;
import com.example.messenger.repositories.RoleRepository;
import com.example.messenger.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class MessengerApplicationTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ChatRepository chatRepository;
	@Autowired
	private MessageRepository messageRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private RoleRepository roleRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private ObjectMapper objectMapper;

	private Message message1;
	private Message message2;
	private Chat chat;

	private Integer chatId;
	private Integer message1Id;
	private Integer message2Id;

	@Container
	public static PostgreSQLContainer<?> postgres =
			new PostgreSQLContainer<>("postgres:15-alpine")
					.withInitScript("testdb.sql");


	@BeforeAll
	public static void beforeAll() {
		postgres.start();
	}

	@AfterAll
	public static void afterAll() {
		postgres.stop();
	}

	@DynamicPropertySource
	public static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
		registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
	}

	@BeforeEach
	@Commit
	public void setup() {
		messageRepository.deleteAll();
		chatRepository.deleteAll();
		userRepository.deleteAll();
		roleRepository.deleteAll();

		Role userRole = new Role();
		userRole.setName("ROLE_USER");
		roleRepository.save(userRole);

		User user1 = new User();
		user1.setUserName("user_1");
		user1.setFirstName("User 1");
		user1.setFirstName("User 1");
		user1.setRegistrationDate(LocalDateTime.now());
		user1.setPassword(passwordEncoder.encode("password"));
		user1.setSex(Sex.MALE);
		user1.setEmail("user1@mail.ru");
		user1.setDeletionIndicator(false);
		userRepository.save(user1);

		User user2 = new User();
		user2.setUserName("user_2");
		user2.setFirstName("User 2");
		user2.setFirstName("User 2");
		user2.setRegistrationDate(LocalDateTime.now());
		user2.setPassword(passwordEncoder.encode("password"));
		user2.setSex(Sex.FEMALE);
		user2.setEmail("user2@mail.ru");
		user2.setDeletionIndicator(false);
		userRepository.save(user2);

		User user3 = new User();
		user3.setUserName("user_3");
		user3.setFirstName("User 3");
		user3.setFirstName("User 3");
		user3.setRegistrationDate(LocalDateTime.now());
		user3.setPassword(passwordEncoder.encode("password"));
		user3.setSex(Sex.FEMALE);
		user3.setEmail("user3@mail.ru");
		user3.setDeletionIndicator(false);
		userRepository.save(user3);

		Chat chat = new Chat();
		chat.setOwner(user1.getUserName());
		chat.setPartner(user2.getUserName());
		chat.setCreatedOn(LocalDateTime.now());
		chat.setLastMessageDate(LocalDateTime.now());
		chat.setMessageList(List.of());
		chatRepository.save(chat);

		Message message1 = new Message();
		message1.setContent("First message");
		message1.setCreatedBy(user1.getUserName());
		message1.setCreatedOn(LocalDateTime.now());
		message1.setChat(chat);
		messageRepository.save(message1);

		Message message2 = new Message();
		message2.setContent("Second message");
		message2.setCreatedBy(user2.getUserName());
		message2.setCreatedOn(LocalDateTime.now());
		message2.setChat(chat);
		messageRepository.save(message2);

		chatId = chat.getId();
		message1Id = message1.getId();
		message2Id = message2.getId();
	}

	@Test
	@Order(1)
	@DisplayName("Test accessing login page")
	public void testAccessingLoginPage() throws Exception {
		mockMvc.perform(get("/auth/login"))
				.andExpect(status().isOk())
				.andExpect(view().name("login"));
	}

    @Test
	@Order(2)
    @WithMockUser(username = "user_1")
    @DisplayName("Should get messages by chat id")
    void shouldGetMessagesByChatId() throws Exception {
        mockMvc.perform(get("/api/messages/chat/{chatId}",chatId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].content").value("First message"))
                .andExpect(jsonPath("$[0].createdBy").value("user_1"));
    }

	@Test
	@Order(3)
	@WithMockUser(username = "user_1")
	@DisplayName("Should get message by id")
	void shouldGetMessageById() throws Exception {
		mockMvc.perform(get("/api/messages/{id}",message1Id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").value("First message"))
				.andExpect(jsonPath("$.createdBy").value("user_1"));
	}

	@Test
	@Order(4)
	@WithMockUser(username = "user_1")
	@DisplayName("Should create message successfully")
	void shouldCreateMessageSuccessfully() throws Exception {
		// given
		MessageDto messageDto = new MessageDto();
		messageDto.setContent("Test message");

		// when/then
		mockMvc.perform(post("/api/messages?chatId={chatId}", chatId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(messageDto)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.content").value("Test message"))
				.andExpect(jsonPath("$.createdBy").value("user_1"));
	}

	@Test
	@Order(5)
	@WithMockUser(username = "user_3")
	@DisplayName("Should return 403 when user not in chat")
	void shouldReturnForbiddenWhenUserNotInChat() throws Exception {
		// given
		MessageDto messageDto = new MessageDto();
		messageDto.setContent("Should not work");

		// when/then
		mockMvc.perform(post("/api/messages?chatId={chatId}", chatId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(messageDto)))
				.andExpect(status().isForbidden());
	}

	@Test
	@Order(6)
	@WithMockUser(username = "user_1")
	@DisplayName("Should delete message")
	void shouldDeleteMessage() throws Exception {
		mockMvc.perform(delete("/api/messages/{id}", message1Id))
				.andExpect(status().isOk());

		// Проверяем, что сообщение действительно удалено
		mockMvc.perform(get("/api/messages/{id}", message1Id))
				.andExpect(status().isNotFound());
	}

	@Test
	@Order(7)
	@WithMockUser(username = "user_1")
	@DisplayName("Should get chats for user")
	void shouldGetUserChats() throws Exception {
		mockMvc.perform(get("/api/chats/my"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].owner").value("user_1"))
				.andExpect(jsonPath("$[0].partner").value("user_2"));
	}

	@Test
	@Order(8)
	@WithMockUser(username = "user_1")
	@DisplayName("Should create new chat")
	void shouldCreateNewChat() throws Exception {
		ChatDto chatDto = new ChatDto();
		mockMvc.perform(post("/api/chats?partner=user_3")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(chatDto)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/chats/my"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].owner").value("user_1"))
				.andExpect(jsonPath("$[0].partner").value("user_2"));
	}

	@Test
	@Order(9)
	@WithMockUser(username = "user_1")
	@DisplayName("Should delete new chat")
	void shouldDeleteChat() throws Exception {
		ChatDto chatDto = new ChatDto();
		mockMvc.perform(post("/api/chats?partner=user_3")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(chatDto)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/chats/my"))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/api/chats/{id}", chatId))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/chats/my"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].owner").value("user_1"))
				.andExpect(jsonPath("$[0].partner").value("user_3"));
	}

}
