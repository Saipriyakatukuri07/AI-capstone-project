package com.bookworm.store.service;

import com.bookworm.store.dto.AuthorDto;
import com.bookworm.store.dto.BookDetailDto;
import com.bookworm.store.dto.BookDto;
import com.bookworm.store.dto.CategoryDto;
import com.bookworm.store.dto.PageResponse;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.BookFormat;
import com.bookworm.store.exception.BadRequestException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.BookMapper;
import com.bookworm.store.repository.AuthorRepository;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.BookSpecifications;
import com.bookworm.store.repository.CategoryRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final BookMapper bookMapper;

    public CatalogService(BookRepository bookRepository, CategoryRepository categoryRepository,
            AuthorRepository authorRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.authorRepository = authorRepository;
        this.bookMapper = bookMapper;
    }

    public List<CategoryDto> listCategories() {
        return categoryRepository.findAll(Sort.by("id")).stream().map(bookMapper::toCategory).toList();
    }

    public PageResponse<BookDto> search(String q, Long categoryId, Long authorId, String language, BookFormat format,
            BigDecimal minPrice, BigDecimal maxPrice, Integer page, Integer size, String sort) {
        if (minPrice != null && minPrice.signum() < 0) {
            throw new BadRequestException("minPrice", "must be greater than or equal to 0");
        }
        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new BadRequestException("maxPrice", "must be greater than or equal to 0");
        }
        Pageable pageable = Paging.pageable(page, size, sort);
        Page<Book> books = bookRepository.findAll(
                BookSpecifications.search(q, categoryId, authorId, language, format, minPrice, maxPrice), pageable);
        return new PageResponse<>(bookMapper.toBooks(books.getContent()), books.getNumber(), books.getSize(),
                books.getTotalElements(), books.getTotalPages());
    }

    public List<BookDto> bestsellers(Integer limit) {
        return bookMapper.toBooks(bookRepository.findBestsellers(Paging.limit(limit)));
    }

    public List<BookDto> newLaunches(Integer limit) {
        return bookMapper.toBooks(bookRepository.findNewLaunches(Paging.limit(limit)));
    }

    public BookDetailDto getBook(Long id) {
        return bookMapper.toDetail(findBook(id));
    }

    public List<BookDto> related(Long id, Integer limit) {
        Pageable pageable = Paging.limit(limit);
        Book book = findBook(id);
        return bookMapper.toBooks(bookRepository.findRelated(book.getId(), book.getAuthor().getId(), pageable));
    }

    public AuthorDto getAuthor(Long id) {
        return authorRepository.findById(id).map(bookMapper::toAuthor)
                .orElseThrow(() -> new NotFoundException("Author not found"));
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new NotFoundException("Book not found"));
    }
}