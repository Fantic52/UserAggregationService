package com.test.task.useraggregatingservice.mapper;

import com.test.task.useraggregatingservice.dto.response.UserResponse;
import com.test.task.useraggregatingservice.model.UserModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    List<UserResponse> toDto(List<UserModel> models);
}
