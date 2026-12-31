package com.bookworm.store.repository;

import com.bookworm.store.entity.Book;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    String PURCHASED_BOOK_IDS = "select oi.book.id from OrderItem oi "
            + "where oi.order.userId = :userId and oi.order.status <> com.bookworm.store.entity.OrderStatus.CANCELLED";

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id in :ids order by b.id")
    List<Book> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);

    @Query("select b from Book b order by b.copiesSold desc, b.id")
    List<Book> findBestsellers(Pageable pageable);

    @Query("select b from Book b order by b.publishedOn desc, b.id")
    List<Book> findNewLaunches(Pageable pageable);

    @Query("select b from Book b where b.id <> :bookId and (b.author.id = :authorId "
            + "or b.id in (select b2.id from Book b2 join b2.categories c2 where c2.id in "
            + "(select c3.id from Book src join src.categories c3 where src.id = :bookId))) "
            + "order by b.copiesSold desc, b.id")
    List<Book> findRelated(@Param("bookId") Long bookId, @Param("authorId") Long authorId, Pageable pageable);

    @Query("select b from Book b where b.id not in (" + PURCHASED_BOOK_IDS + ") and ("
            + "b.author.id in (select oi.book.author.id from OrderItem oi where oi.order.userId = :userId "
            + "and oi.order.status <> com.bookworm.store.entity.OrderStatus.CANCELLED) "
            + "or b.id in (select b2.id from Book b2 join b2.categories c2 where c2.id in "
            + "(select c3.id from OrderItem oi2 join oi2.book ob join ob.categories c3 where oi2.order.userId = :userId "
            + "and oi2.order.status <> com.bookworm.store.entity.OrderStatus.CANCELLED))) "
            + "order by b.copiesSold desc, b.id")
    List<Book> findRecommended(@Param("userId") Long userId, Pageable pageable);

    @Query("select b from Book b where b.id not in (" + PURCHASED_BOOK_IDS + ") order by b.copiesSold desc, b.id")
    List<Book> findBestsellersNotPurchased(@Param("userId") Long userId, Pageable pageable);
}