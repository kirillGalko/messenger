package com.example.messenger.mappers;

import com.example.messenger.dto.ChatDto;
import com.example.messenger.model.Chat;

public class ChatMapper {

    public static ChatDto mapChatToDto(Chat chat) {
        ChatDto chatDto = new ChatDto();
        chatDto.setId(chat.getId());
        chatDto.setOwner(chat.getOwner());
        chatDto.setPartner(chat.getPartner());
        chatDto.setCreatedOn(chat.getCreatedOn());
        chatDto.setLastMessageDate(chat.getLastMessageDate());
        chatDto.setMessageList(chat.getMessageList()
                .stream()
                .map(MessageMapper::mapMessageToDto)
                .toList());
        return chatDto;
    }


}
