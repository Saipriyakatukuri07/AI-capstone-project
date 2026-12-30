package com.bookworm.store.service;

import com.bookworm.store.dto.ReviewDto;
import com.bookworm.store.dto.ReviewRequest;
import com.bookworm.store.entity.Review;
import com.bookworm.store.exception.ConflictException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.BookMapper;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.ReviewRepository;
import com.bookworm.store.repository.UserRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookMapper bookMapper;
    private final Clock clock;

    public ReviewService(ReviewRepository reviewRepository, BookRepository bookRepository,
            UserRepository userRepository, BookMapper bookMapper, Clock clock) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.bookMapper = bookMapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> list(Long bookId) {
        requireBook(bookId);
        return reviewRepository.findByBookIdOrderByCreatedAtDescIdDesc(bookId).stream()
                .map(bookMapper::toReview).toList();
    }

    public ReviewDto create(Long userId, Long bookId, ReviewRequest request) {
        requireBook(bookId);
        if (reviewRepository.existsByBookIdAndUserId(bookId, userId)) {
            throw new ConflictException("You have already reviewed this book");
        }
        Review review = new Review();
        review.setBookId(bookId);
        review.setUser(userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found")));
        review.setRating(request.rating());
        review.setComment(request.comment().trim());
        review.setCreatedAt(clock.instant());
        return bookMapper.toReview(reviewRepository.saveAndFlush(review));
    }

    private void requireBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new NotFoundException("Book not found");
        }
    }
}