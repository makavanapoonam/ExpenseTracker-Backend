package com.example.expensetracker.service.impl;

import com.example.expensetracker.dto.UserCreateDto;
import com.example.expensetracker.dto.UserDto;
import com.example.expensetracker.dto.UserUpdateDto;
import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.UserRepository;
import com.example.expensetracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDto create(UserCreateDto dto) {
        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .passwordHash(dto.getPassword())
                .fullName(dto.getFullName())
                .createdAt(Instant.now())
                .build();

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    @Override
    public UserDto getById(Long id) {
        return userRepository.findById(id).map(this::toDto).orElse(null);
    }

    @Override
    public Page<UserDto> list(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return new PageImpl<>(page.getContent().stream().map(this::toDto).collect(Collectors.toList()), pageable, page.getTotalElements());
    }

    @Override
    public UserDto update(Long id, UserUpdateDto dto) {
        return userRepository.findById(id).map(u -> {
            if (dto.getEmail() != null) u.setEmail(dto.getEmail());
            if (dto.getFullName() != null) u.setFullName(dto.getFullName());
            u.setUpdatedAt(Instant.now());
            return toDto(userRepository.save(u));
        }).orElse(null);
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    private UserDto toDto(User u) {
        return UserDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
