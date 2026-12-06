package com.devsaif.task.management.service.impl;

import com.devsaif.task.management.dto.UserResponse;
import com.devsaif.task.management.exception.ResourceNotFoundException;
import com.devsaif.task.management.mapper.UserMapper;
import com.devsaif.task.management.repository.UserRepository;

import com.devsaif.task.management.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponse gteById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("user with id " + id + " not found"));

    }
}
