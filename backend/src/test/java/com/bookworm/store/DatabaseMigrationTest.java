package com.bookworm.store;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** Migrates a clean bookworm_test database and checks the schema and seed data. */
@SpringBootTest
@ActiveProfiles("test")
@Import(CleanMigrationConfig.class)
class DatabaseMigrationTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void createsAllTables() {
        List<String> tables = jdbc.queryForList(
                "select table_name from information_schema.tables where table_schema = 'public' and table_name <> 'flyway_schema_history'",
                String.class);
        assertThat(tables).containsExactlyInAnyOrder(
                "users", "addresses", "categories", "authors", "publishers", "books", "book_categories",
                "reviews", "wishlist_items", "followed_authors", "coupons", "carts", "cart_items",
                "orders", "order_items", "payments", "gift_point_transactions");
    }

    @Test
    void seedsWireframeBooks() {
        BigDecimal joy = jdbc.queryForObject("select price from books where title = 'Joy of Minimalism'", BigDecimal.class);
        BigDecimal path = jdbc.queryForObject("select price from books where title = 'The Path to Success'", BigDecimal.class);
        assertThat(joy).isEqualByComparingTo("149.00");
        assertThat(path).isEqualByComparingTo("359.00");
    }

    @Test
    void seedsCatalogAndCoupons() {
        assertThat(jdbc.queryForObject("select count(*) from categories", Integer.class)).isEqualTo(21);
        assertThat(jdbc.queryForObject("select count(*) from books", Integer.class)).isEqualTo(23);
        assertThat(jdbc.queryForObject("select count(*) from books b where not exists (select 1 from book_categories bc where bc.book_id = b.id)", Integer.class)).isZero();
        assertThat(jdbc.queryForList("select code from coupons", String.class)).containsExactlyInAnyOrder("SAVE100", "BOOK10");
    }
}
