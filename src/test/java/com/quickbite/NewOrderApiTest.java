package com.quickbite;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NewOrderApiTest {
    private static final String BODY = """
            {"restaurantId": 1,
             "items": [{"menuItemId": 101, "quantity": 2},
                       {"menuItemId": 102, "quantity": 1}]}
            """;

    @Autowired
    MockMvc mvc;

    @Test
    void postCreatesOrderAndLocationServesIt() throws Exception {
        MvcResult created = mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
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
}
