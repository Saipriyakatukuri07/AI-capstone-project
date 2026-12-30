package com.bookworm.store.repository;

import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.WishlistItem;
import com.bookworm.store.entity.WishlistItemId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, WishlistItemId> {

    @Query("select w.book from WishlistItem w where w.id.userId = :userId order by w.addedAt desc, w.id.bookId desc")
    List<Book> findBooksByUserId(@Param("userId") Long userId);
}