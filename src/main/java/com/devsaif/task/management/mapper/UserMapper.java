package com.devsaif.task.management.mapper;

import com.devsaif.task.management.dto.UserResponse;
import com.devsaif.task.management.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(UserEntity userEntity);
}
