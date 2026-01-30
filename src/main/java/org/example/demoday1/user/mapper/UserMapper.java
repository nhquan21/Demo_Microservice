package org.example.demoday1.user.mapper;


import org.example.demoday1.user.application.dto.UserDTO;
import org.example.demoday1.user.application.dto.UserResponse;
import org.example.demoday1.user.domain.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDTO userToUserDTO(User user);
    UserResponse userToUserResponse(User  user);
}
