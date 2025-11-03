package com.test.task.useraggregatingservice.service;

import com.test.task.useraggregatingservice.dto.response.PageResponse;
import com.test.task.useraggregatingservice.dto.response.UserResponse;

public interface UserAggregationService {
    PageResponse<UserResponse> getAllUsers(int page, int size, String name, String surname, String username);
}