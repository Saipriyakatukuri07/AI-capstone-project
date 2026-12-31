package com.bookworm.store.service;

import com.bookworm.store.dto.UpdateProfileRequest;
import com.bookworm.store.dto.UserDto;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.UserMapper;
import com.bookworm.store.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public UserDto getCurrent(Long userId) {
        return userMapper.toUser(find(userId));
    }

    public UserDto update(Long userId, UpdateProfileRequest request) {
        User user = find(userId);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(request.phone());
        return userMapper.toUser(user);
    }

    private User find(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }
}