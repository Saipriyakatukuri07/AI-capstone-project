package com.bookworm.store.dto;

import java.util.List;

public record GiftPointsDto(int balance, List<GiftPointTransactionDto> transactions) {
}