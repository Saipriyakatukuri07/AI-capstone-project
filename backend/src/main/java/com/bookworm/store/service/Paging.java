package com.bookworm.store.service;

import com.bookworm.store.exception.BadRequestException;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Validates page / size / sort / limit query parameters and builds the Pageable. */
public final class Paging {

    static final int DEFAULT_SIZE = 12;
    static final int MAX_SIZE = 50;
    static final int DEFAULT_LIMIT = 8;
    static final Set<String> SORT_FIELDS = Set.of("title", "price", "copiesSold", "publishedOn");

    private Paging() {
    }

    public static Pageable pageable(Integer page, Integer size) {
        int p = page == null ? 0 : page;
        int s = size == null ? DEFAULT_SIZE : size;
        if (p < 0) {
            throw new BadRequestException("page", "must be greater than or equal to 0");
        }
        if (s < 1 || s > MAX_SIZE) {
            throw new BadRequestException("size", "must be between 1 and " + MAX_SIZE);
        }
        return PageRequest.of(p, s);
    }

    /** Sort is "field,dir" with field in the whitelist; the id is added as a stable tie-breaker. */
    public static Pageable pageable(Integer page, Integer size, String sort) {
        Pageable base = pageable(page, size);
        String value = sort == null || sort.isBlank() ? "title,asc" : sort.trim();
        String[] parts = value.split(",", -1);
        String field = parts[0].trim();
        String direction = parts.length > 1 ? parts[1].trim().toLowerCase(Locale.ROOT) : "asc";
        if (parts.length > 2 || !SORT_FIELDS.contains(field) || !(direction.equals("asc") || direction.equals("desc"))) {
            throw new BadRequestException("sort", "must be one of " + SORT_FIELDS + " followed by ,asc or ,desc");
        }
        Sort order = Sort.by(Sort.Direction.fromString(direction), field).and(Sort.by("id"));
        return PageRequest.of(base.getPageNumber(), base.getPageSize(), order);
    }

    public static Pageable limit(Integer limit) {
        int l = limit == null ? DEFAULT_LIMIT : limit;
        if (l < 1 || l > MAX_SIZE) {
            throw new BadRequestException("limit", "must be between 1 and " + MAX_SIZE);
        }
        return PageRequest.of(0, l);
    }
}