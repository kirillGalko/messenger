package com.example.messenger.services;

import com.example.messenger.dto.LoginDto;
import com.example.messenger.dto.UserDto;
import com.example.messenger.exceptions.NotFoundException;
import com.example.messenger.exceptions.UserExistsException;
import com.example.messenger.mappers.UserMapper;
import com.example.messenger.model.Sex;
import com.example.messenger.model.User;
import com.example.messenger.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;

    /**
     * Method for getting user info from database by id
     * @param id - id of the user record in database
     * @return user record from database mapped to data transfer object
     */
    public UserDto getById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        UserDto userDto = UserMapper.mapUserToDto(user);
        return userDto;
    }

    /**
     * Method for getting user info from database by username
     * @param userName - username of the user to get info
     * @return user record from database mapped to data transfer object
     */
    public UserDto getByUserName(String userName) {
        User user = userRepository.findByUserName(userName)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        UserDto userDto = UserMapper.mapUserToDto(user);
        return userDto;
    }

    /**
     * Methdo for creating new user
     * @param userDto - data transfer object of user
     */
    public void createUser(UserDto userDto) {
        User user = UserMapper.mapUserDtoToEntity(userDto);
        if(userRepository.existsByUserName(userDto.getUserName())) {
            throw new UserExistsException("Пользователь с таким username уже существует. Попробуйте другой");
        }
        user.setPassword(encoder.encode(userDto.getPassword()));
        user.setRegistrationDate(LocalDateTime.now());
        user.setDeletionIndicator(false);
        userRepository.save(user);
    }

    /**
     * Method for updating user data
     * @param userDto - data transfer object of user
     */
    public void updateUser(UserDto userDto) {
        User user = userRepository.findById(getCurrentUser().getId())
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        // Обновляем только разрешенные поля
        if (userDto.getFirstName() != null) {
            user.setFirstName(userDto.getFirstName());
        }
        if (userDto.getLastName() != null) {
            user.setLastName(userDto.getLastName());
        }
        if (userDto.getEmail() != null) {
            user.setEmail(userDto.getEmail());
        }
        if (userDto.getSex() != null) {
            user.setSex(Sex.valueOf(userDto.getSex()));
        }

        // Обновление пароля (если передан)
        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            user.setPassword(encoder.encode(userDto.getPassword()));
        }

        userRepository.save(user);
        log.info("User {} updated successfully", user.getUserName());
    }

    /**
     * Method for deleting user. Soft delete is used
     */
    public void deleteUser() {
        String userName = getCurrentUser().getUserName();
        User user = userRepository.findById(getCurrentUser().getId())
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        // Мягкое удаление - помечаем как удаленного
        user.setDeletionIndicator(true);
        // Анонимизируем данные
        user.setUserName("user_" + user.getId());
        user.setFirstName("Deleted");
        user.setLastName("User");
        user.setEmail(null);

        userRepository.save(user);
        log.info("User {} soft deleted", userName);
    }

    /**
     * Метод для аутентификации пользователя
     * @param loginDto содержит username и password
     * @return true если аутентификация успешна
     */
    public boolean authenticateUser(LoginDto loginDto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDto.getUserName(),
                            loginDto.getPassword()
                    )
            );

            // Если аутентификация прошла успешно, сохраняем в контекст
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.info("Пользователь {} успешно аутентифицирован", loginDto.getUserName());
            return true;

        } catch (Exception e) {
            log.error("Ошибка аутентификации для пользователя {}: {}",
                    loginDto.getUserName(), e.getMessage());
            return false;
        }
    }

    /**
     * Проверка, аутентифицирован ли текущий пользователь
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication.getPrincipal() instanceof String &&
                        authentication.getPrincipal().equals("anonymousUser"));
    }

    /**
     * Получение текущего аутентифицированного пользователя
     */
    public UserDto getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return getByUserName(username);
    }
}
