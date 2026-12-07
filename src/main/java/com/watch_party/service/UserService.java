package com.watch_party.service;


import com.watch_party.dto.UserCreateRequest;
import com.watch_party.dto.UserResponse;
import com.watch_party.dto.UserUpdateRequest;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserCreateRequest request);
    UserResponse getUserById(Long id);

    List<UserResponse> getAllUsers();

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);
}
