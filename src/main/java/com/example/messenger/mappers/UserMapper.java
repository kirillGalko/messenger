package com.example.messenger.mappers;

import com.example.messenger.dto.UserDto;
import com.example.messenger.model.Sex;
import com.example.messenger.model.User;

public class UserMapper {

    public static UserDto mapUserToDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setUserName(user.getUserName());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setRegistrationDate(user.getRegistrationDate());
        userDto.setSex(user.getSex().name());
        userDto.setEmail(user.getEmail());
        userDto.setDeletionIndicator(userDto.isDeletionIndicator());
        return userDto;
    }

    public static User mapUserDtoToEntity(UserDto userDto) {
        User user = new User();
        user.setUserName(userDto.getUserName());
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setSex(Sex.valueOf(userDto.getSex()));
        user.setEmail(userDto.getEmail());
        return user;
    }
}
