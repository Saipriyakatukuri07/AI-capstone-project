package com.bookworm.store.repository;

import com.bookworm.store.entity.OrderItem;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /** Ids of in-stock books from the user's non-cancelled orders, most recently bought first. */
    @Query("select b.id from OrderItem oi join oi.order o join oi.book b "
            + "where o.userId = :userId and o.status <> com.bookworm.store.entity.OrderStatus.CANCELLED and b.stock > 0 "
            + "group by b.id order by max(o.createdAt) desc, b.id desc")
    List<Long> findBuyAgainBookIds(@Param("userId") Long userId, Pageable pageable);
}