package com.example.messenger.services;

import com.example.messenger.dto.LoginDto;
import com.example.messenger.dto.UserDto;
import com.example.messenger.exceptions.NotFoundException;
import com.example.messenger.exceptions.UserExistsException;
import com.example.messenger.model.Role;
import com.example.messenger.model.Sex;
import com.example.messenger.model.User;
import com.example.messenger.repositories.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private BCryptPasswordEncoder encoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @InjectMocks
    private UserService userService;

    private User sampleUser;

    private static final int USER_ID = 1;
    private static final String USERNAME = "user_1";
    private static final String PASSWORD = "password";
    private static final String ENCODED_PASSWORD = "encodedPassword123";
    private static final String FIRST_NAME = "Firstname";
    private static final String LAST_NAME = "Lastname";
    private static final LocalDateTime REGISTRATION_DATE = LocalDateTime.now();
    private static final Sex SEX = Sex.MALE;
    private static final String EMAIL = "user1@mai.ru";
    private static final boolean DELETION_INDICATOR = false;
    private static final Collection<Role> ROLES= List.of();

    @BeforeEach
    private void setup() {
        sampleUser = new User();
        sampleUser.setId(USER_ID);
        sampleUser.setUserName(USERNAME);
        sampleUser.setPassword(PASSWORD);
        sampleUser.setFirstName(FIRST_NAME);
        sampleUser.setLastName(LAST_NAME);
        sampleUser.setRegistrationDate(REGISTRATION_DATE);
        sampleUser.setSex(SEX);
        sampleUser.setEmail(EMAIL);
        sampleUser.setDeletionIndicator(DELETION_INDICATOR);
        sampleUser.setRoles(ROLES);
    }

    private void withAuthenticatedUser(String username) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(username);

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void tearDown() {
        // Очищаем контекст после каждого теста
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test by id")
    public void testGetById() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(sampleUser));
        UserDto userDto = userService.getById(USER_ID);
        assertThat(userDto.getId()).isEqualTo(USER_ID);
        assertThat(userDto.getUserName()).isEqualTo(USERNAME);
        assertThat(userDto.getFirstName()).isEqualTo(FIRST_NAME);
        assertThat(userDto.getLastName()).isEqualTo(LAST_NAME);
        assertThat(userDto.getSex()).isEqualTo(SEX.toString());
        assertThat(userDto.getRegistrationDate()).isEqualTo(REGISTRATION_DATE);
        assertThat(userDto.getEmail()).isEqualTo(EMAIL);
        assertThat(userDto.isDeletionIndicator()).isEqualTo(DELETION_INDICATOR);
        verify(userRepository, times(1)).findById(USER_ID);

    }

    @Test
    @DisplayName("Test get user by id when user does not exist")
    public void testGetByIdThrowsException() {
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> userService.getById(USER_ID))
                .withMessage("Пользователь не найден");
    }

    @Test
    @DisplayName("Test get by username")
    public void testGetByUsername() {
        when(userRepository.findByUserName(USERNAME)).thenReturn(Optional.of(sampleUser));
        UserDto userDto = userService.getByUserName(USERNAME);
        assertThat(userDto.getId()).isEqualTo(USER_ID);
        assertThat(userDto.getUserName()).isEqualTo(USERNAME);
        assertThat(userDto.getFirstName()).isEqualTo(FIRST_NAME);
        assertThat(userDto.getLastName()).isEqualTo(LAST_NAME);
        assertThat(userDto.getSex()).isEqualTo(SEX.toString());
        assertThat(userDto.getRegistrationDate()).isEqualTo(REGISTRATION_DATE);
        assertThat(userDto.getEmail()).isEqualTo(EMAIL);
        assertThat(userDto.isDeletionIndicator()).isEqualTo(DELETION_INDICATOR);
        verify(userRepository, times(1)).findByUserName(USERNAME);
    }

    @Test
    @DisplayName("Test get user by username when user does not exist")
    public void testGetByUsernameThrowsException() {
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> userService.getByUserName(USERNAME))
                .withMessage("Пользователь не найден");
    }

    @Test
    @DisplayName("Test create user")
    public void testCreate() {
        when(userRepository.existsByUserName(USERNAME)).thenReturn(false);
        when(encoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        UserDto userDto = new UserDto();
        userDto.setUserName(USERNAME);
        userDto.setPassword(PASSWORD);
        userDto.setFirstName(FIRST_NAME);
        userDto.setLastName(LAST_NAME);
        userDto.setSex(SEX.toString());
        userDto.setEmail(EMAIL);
        userService.createUser(userDto);
        verify(userRepository, times(1)).save(any(User.class));
        verify(encoder, times(1)).encode(PASSWORD);
    }

    @Test
    @DisplayName("Test create user when username already exists")
    public void testCreateUserThrowsUserExistsException() {
        when(userRepository.existsByUserName(USERNAME)).thenReturn(true);
        UserDto userDto = new UserDto();
        userDto.setUserName(USERNAME);
        userDto.setPassword(PASSWORD);
        userDto.setFirstName(FIRST_NAME);
        userDto.setLastName(LAST_NAME);
        userDto.setSex(SEX.toString());
        userDto.setEmail(EMAIL);
        assertThatExceptionOfType(UserExistsException.class)
                .isThrownBy(() -> userService.createUser(userDto))
                .withMessage("Пользователь с таким username уже существует. Попробуйте другой");
    }

    @Test
    @DisplayName("Test update user")
    public void testUpdate() {
        withAuthenticatedUser(USERNAME);
        when(userRepository.findByUserName(USERNAME)).thenReturn(Optional.of(sampleUser));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(sampleUser));
        when(encoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        UserDto userDto = new UserDto();
        userDto.setPassword(PASSWORD);
        userDto.setFirstName(FIRST_NAME);
        userDto.setLastName(LAST_NAME);
        userDto.setSex(SEX.toString());
        userDto.setEmail(EMAIL);
        userService.updateUser(userDto);
        verify(userRepository, times(1)).save(any(User.class));
        verify(encoder, times(1)).encode(PASSWORD);
    }

    @Test
    @DisplayName("Test delete user - soft delete")
    public void testDeleteUser() {

        withAuthenticatedUser(USERNAME);

        when(userRepository.findByUserName(USERNAME)).thenReturn(Optional.of(sampleUser));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(sampleUser));

        userService.deleteUser();

        verify(userRepository, times(1)).save(any(User.class));

    }

    @Test
    @DisplayName("Test delete user when user not found")
    public void testDeleteUserThrowsException() {
        withAuthenticatedUser(USERNAME);

        when(userRepository.findByUserName(USERNAME)).thenReturn(Optional.of(sampleUser));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> userService.deleteUser())
                .withMessage("Пользователь не найден");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Test authenticate user successfully")
    public void testAuthenticateUser_Success() {
        LoginDto loginDto = new LoginDto();
        loginDto.setUserName(USERNAME);
        loginDto.setPassword(PASSWORD);

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        boolean result = userService.authenticateUser(loginDto);

        assertThat(result).isTrue();
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));

        Authentication contextAuth = SecurityContextHolder.getContext().getAuthentication();
        assertThat(contextAuth).isEqualTo(authentication);
    }

    @Test
    @DisplayName("Test authenticate user with wrong credentials should return false")
    public void testAuthenticateUser_WrongCredentials_ShouldReturnFalse() {

        LoginDto loginDto = new LoginDto();
        loginDto.setUserName(USERNAME);
        loginDto.setPassword("wrong_password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Bad credentials"));

        boolean result = userService.authenticateUser(loginDto);

        assertThat(result).isFalse();
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
