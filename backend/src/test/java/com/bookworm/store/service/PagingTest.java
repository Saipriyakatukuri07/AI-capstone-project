package com.bookworm.store.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bookworm.store.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

class PagingTest {

    @Test
    void defaultsToPageZeroSize12SortedByTitleAscending() {
        Pageable p = Paging.pageable(null, null, null);

        assertThat(p.getPageNumber()).isZero();
        assertThat(p.getPageSize()).isEqualTo(12);
        assertThat(p.getSort().getOrderFor("title").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void acceptsWhitelistedSortFields() {
        for (String field : new String[] {"title", "price", "copiesSold", "publishedOn"}) {
            assertThat(Paging.pageable(0, 12, field + ",desc").getSort().getOrderFor(field).getDirection())
                    .isEqualTo(Sort.Direction.DESC);
        }
    }

    @Test
    void rejectsUnknownSortFieldDirectionAndOutOfRangeSizes() {
        assertThatThrownBy(() -> Paging.pageable(0, 12, "password,asc")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> Paging.pageable(0, 12, "price,sideways")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> Paging.pageable(0, 51, null)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> Paging.pageable(0, 0, null)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> Paging.pageable(-1, 12, null)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> Paging.limit(51)).isInstanceOf(BadRequestException.class);
        assertThat(Paging.pageable(0, 50, null).getPageSize()).isEqualTo(50);
        assertThat(Paging.limit(null).getPageSize()).isEqualTo(8);
    }
}