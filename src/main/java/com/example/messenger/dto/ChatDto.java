package com.example.messenger.dto;

import com.example.messenger.model.Message;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Getter
@Setter
@Schema(description = "Сущность чата")
public class ChatDto {
    @Schema(description = "Уникальный идентификатор станции", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private int id;
    @Schema(description = "Имя владельца чата", example = "user_1")
    private String owner;
    @Schema(description = "Имя партнера", example = "user_2")
    private String partner;
    @Schema(description = "Дата создания чата", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdOn;
    @Schema(description = "Дата последнего сообщения в чате", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime lastMessageDate;
    @Schema(description = "Список сообщений чата")
    private List<MessageDto> messageList;
}
