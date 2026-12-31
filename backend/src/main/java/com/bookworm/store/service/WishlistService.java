package com.bookworm.store.service;

import com.bookworm.store.dto.BookDto;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.WishlistItem;
import com.bookworm.store.entity.WishlistItemId;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.BookMapper;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.WishlistItemRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final Clock clock;

    public WishlistService(WishlistItemRepository wishlistRepository, BookRepository bookRepository,
            BookMapper bookMapper, Clock clock) {
        this.wishlistRepository = wishlistRepository;
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<BookDto> list(Long userId) {
        return bookMapper.toBooks(wishlistRepository.findBooksByUserId(userId));
    }

    /** Idempotent: adding a book that is already on the wishlist returns it unchanged. */
    public BookDto add(Long userId, Long bookId) {
        Book book = bookRepository.findById(bookId).orElseThrow(() -> new NotFoundException("Book not found"));
        if (!wishlistRepository.existsById(new WishlistItemId(userId, bookId))) {
            wishlistRepository.save(new WishlistItem(userId, bookId, clock.instant()));
        }
        return bookMapper.toBook(book);
    }

    public void remove(Long userId, Long bookId) {
        WishlistItemId id = new WishlistItemId(userId, bookId);
        if (!wishlistRepository.existsById(id)) {
            throw new NotFoundException("Book is not on the wishlist");
        }
        wishlistRepository.deleteById(id);
    }
}