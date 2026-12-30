package com.bookworm.store.controller;

import com.bookworm.store.dto.ReviewDto;
import com.bookworm.store.dto.ReviewRequest;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/books/{id}/reviews")
    public List<ReviewDto> listReviews(@PathVariable Long id) {
        return reviewService.list(id);
    }

    @PostMapping("/books/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto createReview(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        return reviewService.create(principal.id(), id, request);
    }
}