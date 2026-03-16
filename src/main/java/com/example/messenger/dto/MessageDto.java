package com.example.messenger.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Getter
@Setter
@Schema(description = "Сущность сообщения")
public class MessageDto {
    @Schema(description = "Уникальный идентификатор сообщения", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private int id;
    @Schema(description = "Содержание сообщения", example = "Какой-то текст")
    private String content;
    @Schema(description = "Имя пользователя, создавшего сообщене", example = "user_1", accessMode = Schema.AccessMode.READ_ONLY)
    private String createdBy;
    @Schema(description = "Дата создания сообщения", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdOn;
}
