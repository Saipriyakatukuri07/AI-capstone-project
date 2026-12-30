package com.bookworm.store.service;

import com.bookworm.store.dto.BookDto;
import com.bookworm.store.entity.Book;
import com.bookworm.store.mapper.BookMapper;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.OrderItemRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RecommendationService {

    private final BookRepository bookRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookMapper bookMapper;

    public RecommendationService(BookRepository bookRepository, OrderItemRepository orderItemRepository,
            BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.orderItemRepository = orderItemRepository;
        this.bookMapper = bookMapper;
    }

    /** Books sharing a category or author with the user's purchases, topped up with bestsellers. */
    public List<BookDto> recommended(Long userId, Integer limit) {
        int max = Paging.limit(limit).getPageSize();
        List<Book> result = new ArrayList<>(
                bookRepository.findRecommended(userId, PageRequest.of(0, max)));
        if (result.size() < max) {
            Set<Long> taken = new HashSet<>(result.stream().map(Book::getId).toList());
            bookRepository.findBestsellersNotPurchased(userId, PageRequest.of(0, max + taken.size())).stream()
                    .filter(b -> !taken.contains(b.getId()))
                    .limit(max - result.size())
                    .forEach(result::add);
        }
        return bookMapper.toBooks(result);
    }

    /** Distinct in-stock books from non-cancelled orders, most recently bought first. */
    public List<BookDto> buyAgain(Long userId, Integer limit) {
        List<Long> ids = orderItemRepository.findBuyAgainBookIds(userId, Paging.limit(limit));
        Map<Long, Book> byId = bookRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));
        return bookMapper.toBooks(ids.stream().map(byId::get).toList());
    }
}