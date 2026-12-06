package com.devsaif.task.management.service.impl;

import com.devsaif.task.management.mapper.UserMapper;
import com.devsaif.task.management.repository.UserRepository;
com.devsaif.task.management.service.UserService

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class UserService implements UserService {
    
    private final UserRepository repository;
    private final UserMapper userMapper;
    
}
