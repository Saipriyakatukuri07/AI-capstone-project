package com.bookworm.store.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bookworm.store.dto.BookDto;
import com.bookworm.store.entity.Author;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.BookFormat;
import com.bookworm.store.repository.ReviewRepository;
import com.bookworm.store.repository.ReviewRepository.RatingAverage;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class BookMapperTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-07-18T10:00:00Z"), ZoneOffset.UTC);
    private final ReviewRepository reviews = mock(ReviewRepository.class);
    private final BookMapper mapper = new BookMapper(reviews, clock);

    private static Book book(long id, int deliveryDays) {
        Author author = new Author();
        author.setId(5L);
        author.setName("Daniel Reed");
        Book book = new Book();
        book.setId(id);
        book.setTitle("Book " + id);
        book.setAuthor(author);
        book.setFormat(BookFormat.PAPERBACK);
        book.setLanguage("English");
        book.setPrice(new BigDecimal("149.00"));
        book.setDeliveryDays(deliveryDays);
        return book;
    }

    private static RatingAverage average(long bookId, double value) {
        RatingAverage r = mock(RatingAverage.class);
        when(r.getBookId()).thenReturn(bookId);
        when(r.getAverage()).thenReturn(value);
        return r;
    }

    @Test
    void deliveryDateIsTodayPlusBookDeliveryDays() {
        when(reviews.averageRatings(List.of(1L, 2L))).thenReturn(List.of());

        List<BookDto> dtos = mapper.toBooks(List.of(book(1, 3), book(2, 0)));

        assertThat(dtos.get(0).deliveryDate()).isEqualTo(LocalDate.of(2026, 7, 21));
        assertThat(dtos.get(1).deliveryDate()).isEqualTo(LocalDate.of(2026, 7, 18));
    }

    @Test
    void ratingIsAverageRoundedToOneDecimalAndZeroWhenUnrated() {
        RatingAverage average = average(1, 4.4666);
        when(reviews.averageRatings(List.of(1L, 2L))).thenReturn(List.of(average));

        List<BookDto> dtos = mapper.toBooks(List.of(book(1, 3), book(2, 3)));

        assertThat(dtos.get(0).rating()).isEqualTo(4.5);
        assertThat(dtos.get(1).rating()).isZero();
    }
}