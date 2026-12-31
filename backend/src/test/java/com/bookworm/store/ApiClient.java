package com.bookworm.store;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Thin helper that drives the public API through MockMvc (paths are relative to the /api/v1 context path). */
final class ApiClient {

    static final String CARD_OK = """
            {"orderId": %d, "method": "CREDIT_CARD", "cardNumber": "4111111111111111", "nameOnCard": "Asha Rao",
             "cvv": "123", "expiry": "12/2030"}""";

    static final String ADDRESS = """
            {"firstName": "Asha", "lastName": "Rao", "email": "asha@example.com", "addressLine": "12 MG Road",
             "city": "Bengaluru", "state": "Karnataka", "pin": "560001", "country": "India",
             "phoneCountryCode": "+91", "phoneNumber": "9876543210", "isDefault": true}""";

    private final MockMvc mvc;

    ApiClient(MockMvc mvc) {
        this.mvc = mvc;
    }

    ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request);
    }

    static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    static MockHttpServletRequestBuilder bearer(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }

    static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    static <T> T read(ResultActions result, String path) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), path);
    }

    static long readId(ResultActions result, String path) throws Exception {
        Number id = read(result, path);
        return id.longValue();
    }

    String register(String email) throws Exception {
        ResultActions result = perform(json(post("/auth/register"), """
                {"email": "%s", "password": "Passw0rd!", "firstName": "Asha", "lastName": "Rao", "phone": "9876543210"}
                """.formatted(email))).andExpect(status().isCreated());
        return read(result, "$.token");
    }

    long bookId(String query) throws Exception {
        ResultActions result = perform(get("/books").param("q", query)).andExpect(status().isOk());
        return readId(result, "$.content[0].id");
    }

    long createAddress(String token) throws Exception {
        ResultActions result = perform(bearer(json(post("/addresses"), ADDRESS), token))
                .andExpect(status().isCreated());
        return readId(result, "$.id");
    }

    void addToCart(String token, long bookId, int quantity) throws Exception {
        perform(bearer(json(post("/cart/items"), "{\"bookId\": %d, \"quantity\": %d}".formatted(bookId, quantity)),
                token)).andExpect(status().isOk());
    }

    long checkout(String token, long addressId, int giftPoints) throws Exception {
        ResultActions result = perform(bearer(json(post("/orders"),
                "{\"addressId\": %d, \"giftPoints\": %d}".formatted(addressId, giftPoints)), token))
                .andExpect(status().isCreated());
        return readId(result, "$.id");
    }

    void pay(String token, long orderId) throws Exception {
        perform(bearer(json(post("/payments"), CARD_OK.formatted(orderId)), token)).andExpect(status().isCreated());
    }
}
