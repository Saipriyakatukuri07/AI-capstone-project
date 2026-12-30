package com.bookworm.store;

import static com.bookworm.store.ApiClient.bearer;
import static com.bookworm.store.ApiClient.json;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

/** Catalog, reviews, wishlist, writers, cart, addresses, payments, validation errors and recommendations. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(CleanMigrationConfig.class)
class CatalogApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcTemplate jdbc;

    @Test
    void catalogEndpointsFilterSortAndPaginate() throws Exception {
        ApiClient api = new ApiClient(mvc);

        api.perform(get("/categories")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(21)));
        api.perform(get("/books").param("size", "5").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.totalElements").value(23))
                .andExpect(jsonPath("$.totalPages").value(5))
                .andExpect(jsonPath("$.content[0].title").value("The Spice Table"));
        api.perform(get("/books").param("language", "hindi").param("format", "EBOOK"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Madhushala Reimagined"));
        api.perform(get("/books").param("minPrice", "300").param("maxPrice", "400").param("sort", "price,asc"))
                .andExpect(jsonPath("$.content[*].price", everyItem(greaterThanOrEqualTo(300.0))));
        api.perform(get("/books").param("q", "daniel")).andExpect(jsonPath("$.totalElements").value(2));
        api.perform(get("/books/bestsellers").param("limit", "3"))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].title").value("Joy of Minimalism"));
        api.perform(get("/books/new-launches").param("limit", "1"))
                .andExpect(jsonPath("$[0].title").value("Learn Hindi in 30 Days"));
        long joy = api.bookId("minimal");
        api.perform(get("/books/" + joy))
                .andExpect(jsonPath("$.publisher").value("Lantern House"))
                .andExpect(jsonPath("$.author.name").value("Daniel Reed"))
                .andExpect(jsonPath("$.categories", contains("Non-fiction", "Self Help")))
                .andExpect(jsonPath("$.rating").value(0.0))
                .andExpect(jsonPath("$.stock").exists());
        api.perform(get("/books/" + joy + "/related").param("limit", "3"))
                .andExpect(jsonPath("$[*].id", not(hasItem((int) joy))))
                .andExpect(jsonPath("$[0].title").value("The Path to Success"));
        api.perform(get("/authors/1")).andExpect(jsonPath("$.name").value("Daniel Reed"));
        api.perform(get("/books/999999")).andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        api.perform(get("/authors/999999")).andExpect(status().isNotFound());
    }

    @Test
    void invalidInputIsReportedAs400ProblemJsonWithFieldErrors() throws Exception {
        ApiClient api = new ApiClient(mvc);

        api.perform(json(post("/auth/register"),
                "{\"email\": \"not-an-email\", \"password\": \"short\", \"firstName\": \"A\", \"lastName\": \"B\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.errors[*].field", hasItem("password")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("email")));
        api.perform(json(post("/auth/login"), "{not json")).andExpect(status().isBadRequest());
        api.perform(get("/books").param("sort", "password,asc")).andExpect(status().isBadRequest());
        api.perform(get("/books").param("size", "51")).andExpect(status().isBadRequest());
        api.perform(get("/books").param("format", "PDF")).andExpect(status().isBadRequest());
        api.perform(get("/books/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void reviewsWishlistAndWritersBehaveAsContracted() throws Exception {
        ApiClient api = new ApiClient(mvc);
        String token = api.register(ApiClient.uniqueEmail());
        long book = api.bookId("path to success");

        api.perform(bearer(json(post("/books/" + book + "/reviews"),
                "{\"rating\": 5, \"comment\": \"Simple and inspiring.\"}"), token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewer").value("Asha R."))
                .andExpect(jsonPath("$.rating").value(5));
        api.perform(bearer(json(post("/books/" + book + "/reviews"), "{\"rating\": 4, \"comment\": \"Again\"}"), token))
                .andExpect(status().isConflict());
        api.perform(bearer(json(post("/books/" + book + "/reviews"), "{\"rating\": 6, \"comment\": \"\"}"), token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("rating")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("comment")));
        api.perform(get("/books/" + book + "/reviews")).andExpect(jsonPath("$", hasSize(1)));
        api.perform(get("/books/" + book)).andExpect(jsonPath("$.rating").value(5.0));

        api.perform(bearer(json(post("/wishlist"), "{\"bookId\": " + book + "}"), token))
                .andExpect(status().isCreated());
        api.perform(bearer(json(post("/wishlist"), "{\"bookId\": " + book + "}"), token))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(book));
        api.perform(bearer(get("/wishlist"), token)).andExpect(jsonPath("$", hasSize(1)));
        api.perform(bearer(json(post("/wishlist"), "{\"bookId\": 999999}"), token)).andExpect(status().isNotFound());
        api.perform(bearer(delete("/wishlist/" + book), token)).andExpect(status().isNoContent());
        api.perform(bearer(delete("/wishlist/" + book), token)).andExpect(status().isNotFound());

        api.perform(bearer(json(post("/followed-authors"), "{\"authorId\": 1}"), token))
                .andExpect(status().isCreated());
        api.perform(bearer(json(post("/followed-authors"), "{\"authorId\": 1}"), token))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Daniel Reed"));
        api.perform(bearer(get("/followed-authors"), token)).andExpect(jsonPath("$", hasSize(1)));
        api.perform(bearer(delete("/followed-authors/1"), token)).andExpect(status().isNoContent());
        api.perform(bearer(delete("/followed-authors/1"), token)).andExpect(status().isNotFound());
    }

    @Test
    void cartAndAddressRulesAreEnforced() throws Exception {
        ApiClient api = new ApiClient(mvc);
        String token = api.register(ApiClient.uniqueEmail());
        long joy = api.bookId("minimal");

        api.perform(bearer(get("/cart"), token)).andExpect(jsonPath("$.items", hasSize(0)))
                .andExpect(jsonPath("$.summary.total").value(0.00));
        api.addToCart(token, joy, 2);
        api.addToCart(token, joy, 3); // merges into one line
        api.perform(bearer(get("/cart"), token)).andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].quantity").value(5))
                .andExpect(jsonPath("$.items[0].lineTotal").value(745.00))
                .andExpect(jsonPath("$.summary.itemCount").value(5));
        api.perform(bearer(json(patch("/cart/items/" + joy), "{\"quantity\": 2}"), token))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
        api.perform(bearer(json(patch("/cart/items/999999"), "{\"quantity\": 2}"), token))
                .andExpect(status().isNotFound());
        api.perform(bearer(json(post("/cart/items"), "{\"bookId\": " + joy + ", \"quantity\": 21}"), token))
                .andExpect(status().isBadRequest());
        long ebook = api.bookId("madhushala");
        api.perform(bearer(json(post("/cart/items"), "{\"bookId\": " + ebook + ", \"quantity\": 20}"), token))
                .andExpect(status().isOk());
        api.perform(bearer(delete("/cart/items/" + ebook), token)).andExpect(status().isNoContent());
        api.perform(bearer(json(post("/cart/coupon"), "{\"code\": \"NOPE\"}"), token))
                .andExpect(status().isUnprocessableEntity());
        api.perform(bearer(json(post("/cart/coupon"), "{\"code\": \"SAVE100\"}"), token))
                .andExpect(status().isUnprocessableEntity()); // subtotal 298 < 300
        api.perform(bearer(json(post("/cart/coupon"), "{\"code\": \"book10\"}"), token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.summary.couponCode").value("BOOK10"))
                .andExpect(jsonPath("$.summary.discount").value(29.80));
        api.perform(bearer(delete("/cart/coupon"), token)).andExpect(status().isNoContent());
        api.perform(bearer(get("/cart"), token)).andExpect(jsonPath("$.summary.couponCode").doesNotExist());
        api.perform(bearer(delete("/cart/items/" + ebook), token)).andExpect(status().isNotFound());

        // per-book cap: at most 20 copies in the cart, also when adding repeatedly
        api.addToCart(token, joy, 18);
        api.perform(bearer(json(post("/cart/items"), "{\"bookId\": " + joy + ", \"quantity\": 1}"), token))
                .andExpect(status().isUnprocessableEntity());

        // stock limit: "A Life in Letters" is not bought by any other test; reduce its stock to 3
        long scarce = api.bookId("life in letters");
        jdbc.update("update books set stock = 3 where id = ?", scarce);
        api.addToCart(token, scarce, 3);
        api.perform(bearer(json(post("/cart/items"), "{\"bookId\": " + scarce + ", \"quantity\": 1}"), token))
                .andExpect(status().isUnprocessableEntity());
        api.perform(bearer(json(patch("/cart/items/" + scarce), "{\"quantity\": 4}"), token))
                .andExpect(status().isUnprocessableEntity());
        api.perform(bearer(json(patch("/cart/items/" + scarce), "{\"quantity\": 2}"), token)).andExpect(status().isOk());
        api.perform(bearer(delete("/cart/items/" + scarce), token)).andExpect(status().isNoContent());

        // checkout: empty cart 422, unknown address 404
        long addressId = api.createAddress(token);
        api.perform(bearer(json(post("/orders"), "{\"addressId\": 999999}"), token)).andExpect(status().isNotFound());
        api.perform(bearer(delete("/cart/items/" + joy), token)).andExpect(status().isNoContent());
        api.perform(bearer(json(post("/orders"), "{\"addressId\": " + addressId + "}"), token))
                .andExpect(status().isUnprocessableEntity());

        // addresses: owner scoped, default flag moves, validation
        String other = api.register(ApiClient.uniqueEmail());
        api.perform(bearer(json(put("/addresses/" + addressId), ApiClient.ADDRESS), other))
                .andExpect(status().isNotFound());
        api.perform(bearer(delete("/addresses/" + addressId), other)).andExpect(status().isNotFound());
        long second = api.createAddress(token);
        api.perform(bearer(get("/addresses"), token)).andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].isDefault").value(false))
                .andExpect(jsonPath("$[1].isDefault").value(true));
        api.perform(bearer(json(post("/addresses"), "{\"firstName\": \"A\", \"pin\": \"12\"}"), token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("pin")));
        api.perform(bearer(delete("/addresses/" + second), token)).andExpect(status().isNoContent());
    }

    @Test
    void paymentValidationRulesOwnershipAndProfile() throws Exception {
        ApiClient api = new ApiClient(mvc);
        String token = api.register(ApiClient.uniqueEmail());
        long addressId = api.createAddress(token);
        api.addToCart(token, api.bookId("minimal"), 1);
        long order = api.checkout(token, addressId, 0);

        api.perform(bearer(json(post("/payments"),
                "{\"orderId\": %d, \"method\": \"CREDIT_CARD\"}".formatted(order)), token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("cardNumber")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("cvv")));
        api.perform(bearer(json(post("/payments"),
                "{\"orderId\": %d, \"method\": \"UPI\", \"upiId\": \"nope\"}".formatted(order)), token))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].field").value("upiId"));
        api.perform(bearer(json(post("/payments"), ("{\"orderId\": %d, \"method\": \"CREDIT_CARD\","
                + " \"cardNumber\": \"4111111111110000\", \"nameOnCard\": \"Asha Rao\", \"cvv\": \"123\","
                + " \"expiry\": \"12/2030\"}").formatted(order)), token))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.detail").value("Payment declined"));
        api.perform(bearer(get("/payments/" + order), token)).andExpect(status().isNotFound());
        api.perform(bearer(json(post("/payments"), ("{\"orderId\": %d, \"method\": \"DEBIT_CARD\","
                + " \"cardNumber\": \"4111111111111111\", \"nameOnCard\": \"Asha Rao\", \"cvv\": \"123\","
                + " \"expiry\": \"01/2020\"}").formatted(order)), token))
                .andExpect(status().isUnprocessableEntity());
        api.perform(bearer(json(post("/payments"),
                "{\"orderId\": %d, \"method\": \"UPI\", \"upiId\": \"asha@upi\"}".formatted(order)), token))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.cardLast4").doesNotExist());

        String other = api.register(ApiClient.uniqueEmail());
        api.perform(bearer(get("/orders/" + order), other)).andExpect(status().isNotFound());
        api.perform(bearer(get("/payments/" + order), other)).andExpect(status().isNotFound());
        api.perform(bearer(post("/orders/" + order + "/cancel"), other)).andExpect(status().isNotFound());

        api.perform(bearer(get("/users/me"), token)).andExpect(jsonPath("$.firstName").value("Asha"));
        api.perform(bearer(json(put("/users/me"), "{\"firstName\": \"Meera\", \"lastName\": \"Iyer\"}"), token))
                .andExpect(jsonPath("$.firstName").value("Meera")).andExpect(jsonPath("$.lastName").value("Iyer"));
    }

    @Test
    void recommendationsAndBuyAgainFollowOrderHistory() throws Exception {
        ApiClient api = new ApiClient(mvc);
        String token = api.register(ApiClient.uniqueEmail());
        long addressId = api.createAddress(token);
        long joy = api.bookId("minimal");

        // no history: falls back to bestsellers
        api.perform(bearer(get("/books/recommended").param("limit", "3"), token))
                .andExpect(jsonPath("$", hasSize(3))).andExpect(jsonPath("$[0].title").value("Joy of Minimalism"));
        api.perform(bearer(get("/orders/buy-again"), token)).andExpect(jsonPath("$", hasSize(0)));

        api.addToCart(token, joy, 1);
        long order = api.checkout(token, addressId, 0);

        api.perform(bearer(get("/books/recommended").param("limit", "4"), token))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].id", not(hasItem((int) joy))))
                .andExpect(jsonPath("$[0].title").value("The Path to Success")) // shares categories, most sold
                .andExpect(jsonPath("$[*].title", hasItem("Mindful Mornings")));
        api.perform(bearer(get("/orders/buy-again"), token))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].id").value(joy));

        api.perform(bearer(post("/orders/" + order + "/cancel"), token)).andExpect(status().isOk());
        api.perform(bearer(get("/orders/buy-again"), token)).andExpect(jsonPath("$", hasSize(0)));
        api.perform(bearer(get("/books/recommended").param("limit", "1"), token))
                .andExpect(jsonPath("$[0].title").value("Joy of Minimalism"));
    }
}
