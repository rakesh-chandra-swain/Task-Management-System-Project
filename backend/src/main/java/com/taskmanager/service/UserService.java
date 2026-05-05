package com.taskmanager.service;

import com.taskmanager.dto.UserDTO;
import com.taskmanager.entity.User;

import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers();
    UserDTO getUserById(Long id);
    UserDTO getCurrentUser(String email);
    User findByEmail(String email);
}
