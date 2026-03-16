package com.example.messenger.dto;

import com.example.messenger.model.Sex;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Getter
@Setter
@Schema(description = "Сущность пользователя")
public class UserDto {
    @Schema(description = "Уникальный идентификатор пользователя", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer id;
    @Schema(description = "Уникальное имя пользователя", example = "user_1")
    private String userName;
    @Schema(description = "Пароль", example = "password")
    private String password;
    @Schema(description = "Имя пользователя", example = "John")
    private String firstName;
    @Schema(description = "Фамилия пользователя", example = "Doe")
    private String lastName;
    @Schema(description = "Дата регистрации пользователя", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime registrationDate;
    @Schema(description = "Пол пользователя", example = "MALE")
    private String sex;
    @Schema(description = "E-mail пользователя", example = "john_doe@mail.ru")
    private String email;
    @Schema(description = "Индикатор удаления пользователя", example = "true")
    private boolean deletionIndicator;

}
