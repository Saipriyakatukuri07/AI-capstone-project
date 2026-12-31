package com.bookworm.store.controller;

import com.bookworm.store.dto.BookDto;
import com.bookworm.store.dto.BookIdRequest;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.WishlistService;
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
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public List<BookDto> listWishlist(@AuthenticationPrincipal UserPrincipal principal) {
        return wishlistService.list(principal.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDto addToWishlist(@AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BookIdRequest request) {
        return wishlistService.add(principal.id(), request.bookId());
    }

    @DeleteMapping("/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromWishlist(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long bookId) {
        wishlistService.remove(principal.id(), bookId);
    }
}