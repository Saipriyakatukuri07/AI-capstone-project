package com.bookworm.store.repository;

import com.bookworm.store.entity.Review;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    interface RatingAverage {
        Long getBookId();

        Double getAverage();
    }

    List<Review> findByBookIdOrderByCreatedAtDescIdDesc(Long bookId);

    boolean existsByBookIdAndUserId(Long bookId, Long userId);

    @Query("select r.bookId as bookId, avg(r.rating) as average from Review r "
            + "where r.bookId in :bookIds group by r.bookId")
    List<RatingAverage> averageRatings(@Param("bookIds") Collection<Long> bookIds);
}