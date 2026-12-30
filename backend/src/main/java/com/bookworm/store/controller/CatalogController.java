package com.bookworm.store.controller;

import com.bookworm.store.dto.AuthorDto;
import com.bookworm.store.dto.BookDetailDto;
import com.bookworm.store.dto.BookDto;
import com.bookworm.store.dto.CategoryDto;
import com.bookworm.store.dto.PageResponse;
import com.bookworm.store.entity.BookFormat;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.CatalogService;
import com.bookworm.store.service.RecommendationService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogController {

    private final CatalogService catalogService;
    private final RecommendationService recommendationService;

    public CatalogController(CatalogService catalogService, RecommendationService recommendationService) {
        this.catalogService = catalogService;
        this.recommendationService = recommendationService;
    }

    @GetMapping("/categories")
    public List<CategoryDto> listCategories() {
        return catalogService.listCategories();
    }

    @GetMapping("/books")
    public PageResponse<BookDto> searchBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) BookFormat format,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return catalogService.search(q, categoryId, authorId, language, format, minPrice, maxPrice, page, size, sort);
    }

    @GetMapping("/books/bestsellers")
    public List<BookDto> listBestsellers(@RequestParam(required = false) Integer limit) {
        return catalogService.bestsellers(limit);
    }

    @GetMapping("/books/new-launches")
    public List<BookDto> listNewLaunches(@RequestParam(required = false) Integer limit) {
        return catalogService.newLaunches(limit);
    }

    @GetMapping("/books/recommended")
    public List<BookDto> listRecommendedBooks(@AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Integer limit) {
        return recommendationService.recommended(principal.id(), limit);
    }

    @GetMapping("/books/{id}")
    public BookDetailDto getBook(@PathVariable Long id) {
        return catalogService.getBook(id);
    }

    @GetMapping("/books/{id}/related")
    public List<BookDto> listRelatedBooks(@PathVariable Long id, @RequestParam(required = false) Integer limit) {
        return catalogService.related(id, limit);
    }

    @GetMapping("/authors/{id}")
    public AuthorDto getAuthor(@PathVariable Long id) {
        return catalogService.getAuthor(id);
    }
}