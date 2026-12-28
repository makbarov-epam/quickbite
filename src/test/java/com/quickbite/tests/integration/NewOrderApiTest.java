package com.quickbite.tests.integration;

import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@QuickBiteIntegrationTest
@Transactional
class NewOrderApiTest {
    private static final String BODY = """
            {"restaurantId": 1, "customerId": 1, "deliveryAddressId": 1,
             "items": [{"menuItemId": 101, "quantity": 2},
                       {"menuItemId": 102, "quantity": 1}]}
            """;

    @Autowired
    MockMvc mvc;

    @Test
    void postCreatesOrderAndLocationServesIt() throws Exception {
        MvcResult created = mvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern(".*/api/orders/\\d+")))
                .andExpect(jsonPath("$.total.amount").value("19.20"))
                .andReturn();

        String location = created.getResponse().getHeader("Location");
        assertThat(location).isNotNull();

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total.amount").value("19.20"))
                .andExpect(content -> assertThat(content.getResponse().getContentAsString())
                        .isEqualTo(created.getResponse().getContentAsString()));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"restaurantId\":1,\"customerId\":1,\"deliveryAddressId\":1,\"items\":[]}",
            "{\"restaurantId\":1,\"customerId\":1,\"deliveryAddressId\":1,\"items\":[{\"menuItemId\":101,\"quantity\":0}]}",
            "{\"restaurantId\":1,\"customerId\":1,\"deliveryAddressId\":1,\"items\":[{\"menuItemId\":102,\"quantity\":5000}]}",
            "{\"restaurantId\":1,\"customerId\":1,\"deliveryAddressId\":1,\"items\":[{\"menuItemId\":101}]}",
            "{\"customerId\":1,\"deliveryAddressId\":1,\"items\":[{\"menuItemId\":101,\"quantity\":1}]}",
            "{\"restaurantId\":1,\"customerId\":1,\"deliveryAddressId\":1,\"items\":[{\"menuItemId\":101,\"quantity\":1},{\"menuItemId\":101,\"quantity\":2}]}"
    })
    void rejectsMalformedOrders(String body) throws Exception {
        mvc.perform(post("/api/orders").contentType(APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }
}
