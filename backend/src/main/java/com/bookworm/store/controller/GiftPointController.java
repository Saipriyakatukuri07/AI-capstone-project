package com.bookworm.store.controller;

import com.bookworm.store.dto.GiftPointsDto;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.GiftPointService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GiftPointController {

    private final GiftPointService giftPointService;

    public GiftPointController(GiftPointService giftPointService) {
        this.giftPointService = giftPointService;
    }

    @GetMapping("/gift-points")
    public GiftPointsDto getGiftPoints(@AuthenticationPrincipal UserPrincipal principal) {
        return giftPointService.get(principal.id());
    }
}