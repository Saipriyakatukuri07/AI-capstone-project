package com.bookworm.store;

import static com.bookworm.store.ApiClient.bearer;
import static com.bookworm.store.ApiClient.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** End-to-end purchase flow against the real PostgreSQL test database. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(CleanMigrationConfig.class)
class PurchaseFlowTest {

    private static final String WINDOW_MESSAGE = "Orders can only be cancelled within 48 hours of placing them";

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcTemplate jdbc;

    @Test
    void registerSearchCartCouponCheckoutPayCancel() throws Exception {
        ApiClient api = new ApiClient(mvc);
        String email = ApiClient.uniqueEmail();

        // register -> 201 + Location + token; duplicate -> 409 problem+json
        api.perform(json(post("/auth/register"), """
                {"email": "%s", "password": "Passw0rd!", "firstName": "Asha", "lastName": "Rao"}""".formatted(email)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/users/me")))
                .andExpect(jsonPath("$.expiresInSeconds").value(3600))
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.user.giftPoints").value(0));
        api.perform(json(post("/auth/register"), """
                {"email": "%s", "password": "Passw0rd!", "firstName": "Asha", "lastName": "Rao"}""".formatted(email)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.type").value("about:blank"));

        // login: wrong password -> 401, correct -> token
        api.perform(json(post("/auth/login"), "{\"email\": \"%s\", \"password\": \"wrong-password\"}".formatted(email)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        String token = ApiClient.read(api.perform(json(post("/auth/login"),
                "{\"email\": \"%s\", \"password\": \"Passw0rd!\"}".formatted(email))).andExpect(status().isOk()),
                "$.token");

        // search (public) and add two books to the cart
        long joy = api.bookId("minimal");
        long path = api.bookId("path to success");
        int joyStock = jdbc.queryForObject("select stock from books where id = ?", Integer.class, joy);
        api.perform(get("/books").param("q", "REED").param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].title").value(hasItem("Joy of Minimalism")))
                .andExpect(jsonPath("$.content[0].deliveryDate").exists())
                .andExpect(jsonPath("$.size").value(12));
        api.addToCart(token, joy, 1);
        api.addToCart(token, path, 1);

        // coupon: 508.00 + 60.96 tax - 100 = 468.96
        api.perform(bearer(json(post("/cart/coupon"), "{\"code\": \"SAVE100\"}"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.summary.itemCount").value(2))
                .andExpect(jsonPath("$.summary.subtotal").value(508.00))
                .andExpect(jsonPath("$.summary.tax").value(60.96))
                .andExpect(jsonPath("$.summary.discount").value(100.00))
                .andExpect(jsonPath("$.summary.couponCode").value("SAVE100"))
                .andExpect(jsonPath("$.summary.total").value(468.96));

        // address -> checkout
        long addressId = api.createAddress(token);
        ResultActions placed = api.perform(bearer(json(post("/orders"),
                "{\"addressId\": %d, \"giftPoints\": 0}".formatted(addressId)), token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.total").value(468.96))
                .andExpect(jsonPath("$.couponCode").value("SAVE100"))
                .andExpect(jsonPath("$.cancellable").value(true))
                .andExpect(jsonPath("$.address.isDefault").value(true))
                .andExpect(jsonPath("$.items.length()").value(2));
        long orderId = ApiClient.readId(placed, "$.id");
        placed.andExpect(header().string("Location", endsWith("/orders/" + orderId)));
        api.perform(bearer(get("/cart"), token)).andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.summary.couponCode").doesNotExist());
        assertThat(jdbc.queryForObject("select stock from books where id = ?", Integer.class, joy))
                .isEqualTo(joyStock - 1);
        api.perform(bearer(get("/addresses"), token)).andExpect(jsonPath("$[0].id").value(addressId));
        api.perform(bearer(delete("/addresses/" + addressId), token)).andExpect(status().isConflict());
        api.perform(bearer(json(put("/addresses/" + addressId), ApiClient.ADDRESS), token)).andExpect(status().isConflict());

        // pay: only the last 4 digits come back; points earned = floor(468.96 / 100) = 4
        api.perform(bearer(json(post("/payments"), ApiClient.CARD_OK.formatted(orderId)), token))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/payments/" + orderId)))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.cardLast4").value("1111"))
                .andExpect(jsonPath("$.amount").value(468.96))
                .andExpect(jsonPath("$.transactionRef").value(matchesPattern("TXN-[0-9A-F]{12}")))
                .andExpect(content().string(not(containsString("4111111111111111"))))
                .andExpect(content().string(not(containsString("\"cvv\""))));
        api.perform(bearer(get("/orders/" + orderId), token)).andExpect(jsonPath("$.status").value("PAID"));
        api.perform(bearer(json(post("/payments"), ApiClient.CARD_OK.formatted(orderId)), token))
                .andExpect(status().isConflict());
        api.perform(bearer(get("/gift-points"), token))
                .andExpect(jsonPath("$.balance").value(4))
                .andExpect(jsonPath("$.transactions[0].type").value("EARNED"));

        // cancel -> CANCELLED, stock and points restored; second cancel -> 409; no token -> 401
        api.perform(bearer(post("/orders/" + orderId + "/cancel"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancellable").value(false))
                .andExpect(jsonPath("$.cancelledAt").exists());
        assertThat(jdbc.queryForObject("select stock from books where id = ?", Integer.class, joy)).isEqualTo(joyStock);
        api.perform(bearer(get("/gift-points"), token)).andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.transactions[0].points").value(-4))
                .andExpect(jsonPath("$.transactions[0].type").value("REFUNDED"));
        api.perform(bearer(get("/payments/" + orderId), token)).andExpect(jsonPath("$.status").value("REFUNDED"));
        api.perform(bearer(post("/orders/" + orderId + "/cancel"), token))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Order is already cancelled"));
        api.perform(post("/orders/" + orderId + "/cancel"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void cancellationWindowIs48HoursMeasuredFromOrderCreation() throws Exception {
        ApiClient api = new ApiClient(mvc);
        String token = api.register(ApiClient.uniqueEmail());
        long addressId = api.createAddress(token);
        long book = api.bookId("minimal");

        api.addToCart(token, book, 1);
        long recentOrder = api.checkout(token, addressId, 0);
        api.addToCart(token, book, 1);
        long staleOrder = api.checkout(token, addressId, 0);
        jdbc.update("update orders set created_at = now() - interval '47 hours' where id = ?", recentOrder);
        jdbc.update("update orders set created_at = now() - interval '49 hours' where id = ?", staleOrder);

        api.perform(bearer(get("/orders/" + staleOrder), token)).andExpect(jsonPath("$.cancellable").value(false));
        api.perform(bearer(post("/orders/" + staleOrder + "/cancel"), token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(WINDOW_MESSAGE));
        api.perform(bearer(get("/orders/" + recentOrder), token)).andExpect(jsonPath("$.cancellable").value(true));
        api.perform(bearer(post("/orders/" + recentOrder + "/cancel"), token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));

        api.perform(bearer(get("/orders").param("size", "1"), token))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].id").value(recentOrder));
    }

    @Test
    void giftPointsAreRedeemedAtCheckoutWithinBalanceAndPayableLimits() throws Exception {
        ApiClient api = new ApiClient(mvc);
        String token = api.register(ApiClient.uniqueEmail());
        long addressId = api.createAddress(token);
        long book = api.bookId("minimal");
        api.addToCart(token, book, 3);
        api.pay(token, api.checkout(token, addressId, 0));
        api.perform(bearer(get("/gift-points"), token)).andExpect(jsonPath("$.balance").value(5)); // 500.64 -> 5

        api.addToCart(token, book, 1); // 149.00 + 17.88 tax = 166.88 payable
        api.perform(bearer(json(post("/orders"), "{\"addressId\": %d, \"giftPoints\": 6}".formatted(addressId)),
                token)).andExpect(status().isUnprocessableEntity());
        api.perform(bearer(json(post("/orders"), "{\"addressId\": %d, \"giftPoints\": 5}".formatted(addressId)),
                token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.giftPointsUsed").value(5))
                .andExpect(jsonPath("$.total").value(161.88));
        api.perform(bearer(get("/gift-points"), token)).andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.transactions[0].type").value("REDEEMED"))
                .andExpect(jsonPath("$.transactions[0].points").value(-5));
    }

    @Test
    void protectedEndpointsRejectMissingOrInvalidTokensWithProblemJson() throws Exception {
        ApiClient api = new ApiClient(mvc);

        api.perform(get("/cart")).andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        api.perform(bearer(get("/cart"), "not-a-jwt")).andExpect(status().isUnauthorized());
        api.perform(get("/books/recommended")).andExpect(status().isUnauthorized());
        api.perform(get("/books/bestsellers")).andExpect(status().isOk());
        api.perform(post("/books/1/reviews")).andExpect(status().isUnauthorized());
    }
}
