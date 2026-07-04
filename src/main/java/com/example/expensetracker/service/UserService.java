package com.example.expensetracker.service;

import com.example.expensetracker.dto.UserCreateDto;
import com.example.expensetracker.dto.UserDto;
import com.example.expensetracker.dto.UserUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserDto create(UserCreateDto dto);
    UserDto getById(Long id);
    Page<UserDto> list(Pageable pageable);
    UserDto update(Long id, UserUpdateDto dto);
    void delete(Long id);
}
