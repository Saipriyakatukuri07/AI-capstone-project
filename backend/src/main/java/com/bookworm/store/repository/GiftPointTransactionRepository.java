package com.bookworm.store.repository;

import com.bookworm.store.entity.GiftPointTransaction;
import com.bookworm.store.entity.GiftPointType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GiftPointTransactionRepository extends JpaRepository<GiftPointTransaction, Long> {

    List<GiftPointTransaction> findByUserIdOrderByCreatedAtDescIdDesc(Long userId);

    @Query("select coalesce(sum(t.points), 0) from GiftPointTransaction t "
            + "where t.orderId = :orderId and t.type = :type")
    long sumPointsByOrderAndType(@Param("orderId") Long orderId, @Param("type") GiftPointType type);
}