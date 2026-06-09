package com.java.fashionshop.services;

import com.java.fashionshop.dto.UserDTO;
import com.java.fashionshop.dto.UserPageResponseDTO;
import com.java.fashionshop.request.CreateUserRequest;
import com.java.fashionshop.request.UpdateUserRequest;

public interface AdminUserManagementService {
    UserPageResponseDTO getUsers(
            int page,
            int size,
            String keyword,
            String role,
            Boolean status,
            String sortBy,
            String sortDir
    );

    UserDTO getUserById(Integer userId);

    UserDTO createUser(CreateUserRequest request, String baseUrl);

    UserDTO updateUser(Integer userId, UpdateUserRequest request, String baseUrl);

    UserDTO updateUserStatus(Integer userId, boolean status);

    void deleteUser(Integer userId);
}
