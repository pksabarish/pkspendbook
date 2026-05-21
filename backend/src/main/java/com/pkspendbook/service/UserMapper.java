package com.pkspendbook.service;

import com.pkspendbook.dto.UserProfileDto;
import com.pkspendbook.entity.PkspendbookUser;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserProfileDto toDto(PkspendbookUser user) {
        return new UserProfileDto(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getPictureUrl(),
                user.getWhatsappNumber());
    }
}
