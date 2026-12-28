package com.quickbite.tests.integration;

import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@QuickBiteIntegrationTest
@TestPropertySource(properties = "quickbite.orders.max-lines=2")
@Transactional
class OrderLimitsConfigTest {
    @Autowired
    MockMvc mvc;

    @Test
    void configuredLineLimitIsEnforced() throws Exception {
        mvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"restaurantId":1,"customerId":1,"deliveryAddressId":1,"items":[{"menuItemId":101,"quantity":1}, {"menuItemId":102,"quantity":1},
                                {"menuItemId":103,"quantity":1}]}"""))
                .andExpect(status().isUnprocessableEntity());
    }
}
