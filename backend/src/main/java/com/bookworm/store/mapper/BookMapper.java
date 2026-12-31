package com.bookworm.store.mapper;

import com.bookworm.store.dto.AuthorDto;
import com.bookworm.store.dto.BookDetailDto;
import com.bookworm.store.dto.BookDto;
import com.bookworm.store.dto.CategoryDto;
import com.bookworm.store.dto.ReviewDto;
import com.bookworm.store.entity.Author;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.Category;
import com.bookworm.store.entity.Review;
import com.bookworm.store.entity.User;
import com.bookworm.store.repository.ReviewRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Maps catalog entities to DTOs; ratings for a whole list are loaded with a single query. */
@Component
public class BookMapper {

    private final ReviewRepository reviewRepository;
    private final Clock clock;

    public BookMapper(ReviewRepository reviewRepository, Clock clock) {
        this.reviewRepository = reviewRepository;
        this.clock = clock;
    }

    public BookDto toBook(Book book) {
        return toBooks(List.of(book)).get(0);
    }

    public List<BookDto> toBooks(Collection<Book> books) {
        if (books.isEmpty()) {
            return List.of();
        }
        Map<Long, Double> averages = new HashMap<>();
        reviewRepository.averageRatings(books.stream().map(Book::getId).toList())
                .forEach(r -> averages.put(r.getBookId(), r.getAverage()));
        LocalDate today = LocalDate.now(clock);
        return books.stream().map(b -> toBook(b, averages.getOrDefault(b.getId(), 0.0), today)).toList();
    }

    public BookDetailDto toDetail(Book b) {
        BookDto d = toBook(b);
        return new BookDetailDto(d.id(), d.title(), d.description(), d.authorId(), d.authorName(), d.format(),
                d.language(), d.price(), d.coverImageUrl(), d.categories(), d.rating(), d.deliveryDate(),
                b.getPublisher() == null ? null : b.getPublisher().getName(), b.getStock(), b.getCopiesSold(),
                b.getPublishedOn(), toAuthor(b.getAuthor()));
    }

    public BookDto toBook(Book b, double averageRating, LocalDate today) {
        List<String> categories = b.getCategories().stream().map(Category::getName)
                .sorted(Comparator.naturalOrder()).toList();
        double rating = BigDecimal.valueOf(averageRating).setScale(1, RoundingMode.HALF_UP).doubleValue();
        return new BookDto(b.getId(), b.getTitle(), b.getDescription(), b.getAuthor().getId(),
                b.getAuthor().getName(), b.getFormat(), b.getLanguage(), b.getPrice(), b.getCoverImageUrl(),
                categories, rating, today.plusDays(b.getDeliveryDays()));
    }

    public AuthorDto toAuthor(Author a) {
        return new AuthorDto(a.getId(), a.getName(), a.getBio());
    }

    public CategoryDto toCategory(Category c) {
        return new CategoryDto(c.getId(), c.getName(), c.getSlug());
    }

    public ReviewDto toReview(Review r) {
        User u = r.getUser();
        String reviewer = u.getFirstName() + " " + u.getLastName().charAt(0) + ".";
        return new ReviewDto(r.getId(), r.getBookId(), reviewer, r.getRating(), r.getComment(), r.getCreatedAt());
    }
}