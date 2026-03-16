package com.example.messenger.controllers;

import com.example.messenger.dto.UserDto;
import com.example.messenger.exceptions.IncorrectUserException;
import com.example.messenger.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Controller", description = "Получение данных пользователя, создание, изменение и удаление пользователя")
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    @Operation(summary = "Get user by id", description = "Получение данных ползователя по id")
    public UserDto getUserById(
            @PathVariable(name = "id") @Parameter(description = "Идентификатор пользователя") Integer id) {
        return userService.getById(id);
    }

    @GetMapping("/byName")
    @Operation(summary = "Get user by username", description = "Получение данных пользователя по username")
    public UserDto getByUserName(
            @RequestParam(name = "userName") @Parameter(description = "Имя пользователя") String userName) {
        return userService.getByUserName(userName);
    }

    @PostMapping()
    @Operation(summary = "Create new user", description = "Создане нового пользователя")
    public void createUser(
            @RequestBody @Parameter(description = "Объект пользователя") UserDto userDto) {
        userService.createUser(userDto);
    }

    @PutMapping("/profile")
    @Operation(summary = "Update user", description = "Обновление данных пользователя")
    public void updateUser(
            @RequestBody @Parameter(description = "Объект пользователя") UserDto userDto) {
        userService.updateUser(userDto);
    }

    @DeleteMapping("/profile")
    @Operation(summary = "Delete user", description = "Удаление пользователя")
    public void deleteUser() {
        userService.deleteUser();
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleException(IncorrectUserException e) {
        log.error(e.getMessage());
        return "Error: " + e.getMessage();
    }
}


