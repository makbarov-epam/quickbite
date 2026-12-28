package com.quickbite.tests.integration.slice;

import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderItem;
import com.quickbite.ordering.OrderService;
import com.quickbite.ordering.web.OrderController;
import com.quickbite.ordering.web.PlaceOrderCommand;
import com.quickbite.shared.Address;
import com.quickbite.shared.Money;
import com.quickbite.shared.exceptions.RestaurantClosedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {
    static final String VALID = """
            {"restaurantId":1,"customerId":1,"deliveryAddressId":1,"items":[{"menuItemId":101,"quantity":2}]}""";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    OrderService orderService;

    @Test
    void createdOrderHasLocationAndTotal() throws Exception {
        Order order = new Order(42L, 1, 1L, new Address("1 Old St", "Berlin", "10115", null), List.of(new OrderItem(101L, "Plov", Money.of("8.50", "EUR"), 2)), Instant.parse("2026-11-09T11:00:00Z"));
        when(orderService.placeOrder(any(PlaceOrderCommand.class))).thenReturn(order);
        mvc.perform(post("/api/orders").contentType(APPLICATION_JSON).content(VALID)).andExpect(status().isCreated()).andExpect(header().string("Location", endsWith("/api/orders/42"))).andExpect(jsonPath("$.total.amount").value("17.00")).andExpect(jsonPath("$.customerId").value(1)).andExpect(jsonPath("$.deliveryAddress.city").value("Berlin"));
    }

    @Test
    void closedRestaurantIsAConflict() throws Exception {
        when(orderService.placeOrder(any(PlaceOrderCommand.class)))
                .thenThrow(new RestaurantClosedException("Night Noodles"));

        mvc.perform(post("/api/orders").contentType(APPLICATION_JSON).content(VALID))
                .andExpect(status()
                        .isConflict()).
                andExpect(content().
                        contentType(MediaType.APPLICATION_PROBLEM_JSON)).
                andExpect(jsonPath("$.type").
                        value(endsWith("/restaurant-closed")));
    }

    @Test
    void customerAndAddressAreRequired() throws Exception {
        mvc.perform(post("/api/orders").contentType(APPLICATION_JSON)
                        .content("{\"restaurantId\":1,\"customerId\":0,\"items\":[{\"menuItemId\":101,\"quantity\":2}]}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(orderService);
    }

    @Test
    void invalidRequestNeverReachesTheService() throws Exception {
        mvc.perform(post("/api/orders").contentType(APPLICATION_JSON).content("{\"items\":[]}")).andExpect(status().isBadRequest());
        verifyNoInteractions(orderService);
    }
}
