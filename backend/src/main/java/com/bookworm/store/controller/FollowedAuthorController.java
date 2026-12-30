package com.bookworm.store.controller;

import com.bookworm.store.dto.AuthorDto;
import com.bookworm.store.dto.AuthorIdRequest;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.FollowedAuthorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/followed-authors")
public class FollowedAuthorController {

    private final FollowedAuthorService followedAuthorService;

    public FollowedAuthorController(FollowedAuthorService followedAuthorService) {
        this.followedAuthorService = followedAuthorService;
    }

    @GetMapping
    public List<AuthorDto> listFollowedAuthors(@AuthenticationPrincipal UserPrincipal principal) {
        return followedAuthorService.list(principal.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorDto followAuthor(@AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AuthorIdRequest request) {
        return followedAuthorService.follow(principal.id(), request.authorId());
    }

    @DeleteMapping("/{authorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollowAuthor(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long authorId) {
        followedAuthorService.unfollow(principal.id(), authorId);
    }
}