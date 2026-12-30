package com.bookworm.store.controller;

import com.bookworm.store.dto.UpdateProfileRequest;
import com.bookworm.store.dto.UserDto;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public UserDto getCurrentUser(@AuthenticationPrincipal UserPrincipal principal) {
        return userService.getCurrent(principal.id());
    }

    @PutMapping
    public UserDto updateCurrentUser(@AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        return userService.update(principal.id(), request);
    }
}