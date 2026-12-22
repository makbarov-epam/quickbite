package com.quickbite;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class CatalogApiTest {
    @Autowired
    MockMvc mvc;

    @Test
    void listsRestaurants() throws Exception {
        mvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name")
                        .value("Plov House"))
                .andExpect(jsonPath("$[0].openNow")
                        .value(true));
    }

    @Test
    void menuPricesAreStrings() throws Exception {
        mvc.perform(get("/api/restaurants/1/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == 101)].price.amount")
                        .value("8.50"))
                .andExpect(jsonPath("$[0].portionsLeft")
                        .doesNotExist());
    }
}
