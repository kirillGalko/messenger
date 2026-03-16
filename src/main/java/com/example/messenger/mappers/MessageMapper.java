package com.example.messenger.mappers;


import com.example.messenger.dto.MessageDto;
import com.example.messenger.model.Message;

public class MessageMapper {

    public static MessageDto mapMessageToDto(Message message) {
        MessageDto messageDto = new MessageDto();
        messageDto.setId(message.getId());
        messageDto.setContent(message.getContent());
        messageDto.setCreatedBy(message.getCreatedBy());
        messageDto.setCreatedOn(message.getCreatedOn());
        return messageDto;
    }

    public static Message mapMessageDtoToEntity(MessageDto messageDto) {
        Message message = new Message();
        message.setContent(messageDto.getContent());
        return message;
    }
}
