package com.bookworm.store.mapper;

import com.bookworm.store.dto.GiftPointTransactionDto;
import com.bookworm.store.dto.OrderDto;
import com.bookworm.store.dto.OrderItemDto;
import com.bookworm.store.dto.PaymentDto;
import com.bookworm.store.entity.GiftPointTransaction;
import com.bookworm.store.entity.Order;
import com.bookworm.store.entity.OrderItem;
import com.bookworm.store.entity.Payment;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    private final UserMapper userMapper;

    public OrderMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public OrderDto toOrder(Order o, boolean cancellable) {
        List<OrderItemDto> items = o.getItems().stream().map(this::toItem).toList();
        return new OrderDto(o.getId(), o.getStatus(), items, o.getSubtotal(), o.getTax(), o.getDeliveryCharge(),
                o.getCouponCode(), o.getDiscount(), o.getGiftPointsUsed(), o.getTotal(), o.getExpectedDelivery(),
                o.getCreatedAt(), o.getCancelledAt(), cancellable, userMapper.toAddress(o.getAddress()));
    }

    private OrderItemDto toItem(OrderItem i) {
        return new OrderItemDto(i.getBook().getId(), i.getBook().getTitle(), i.getBook().getAuthor().getName(),
                i.getBook().getCoverImageUrl(), i.getQuantity(), i.getUnitPrice(), i.getDeliveryDate());
    }

    public PaymentDto toPayment(Payment p) {
        return new PaymentDto(p.getId(), p.getOrderId(), p.getMethod(), p.getStatus(), p.getAmount(),
                p.getCardLast4(), p.getTransactionRef(), p.getCreatedAt());
    }

    public GiftPointTransactionDto toGiftPointTransaction(GiftPointTransaction t) {
        return new GiftPointTransactionDto(t.getId(), t.getPoints(), t.getType(), t.getOrderId(), t.getCreatedAt());
    }
}