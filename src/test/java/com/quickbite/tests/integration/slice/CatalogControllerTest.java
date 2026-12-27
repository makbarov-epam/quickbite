package com.quickbite.tests.integration.slice;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.OpeningHours;
import com.quickbite.catalog.Restaurant;
import com.quickbite.catalog.web.CatalogController;
import com.quickbite.shared.exceptions.NotFoundException;
import com.quickbite.tests.shared.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CatalogController.class)
public class CatalogControllerTest {
    // 12:00 in Berlin (CET)
    private static final Instant NOON = Instant.parse("2026-11-09T11:00:00Z");

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        Clock clock() {
            return Clock.fixed(NOON, ZoneOffset.UTC);
        }
    }

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MenuCatalog catalog;

    Restaurant open;
    Restaurant closed;

    @BeforeEach
    void setUp() {
        open = new Restaurant(1L, "Plov House", "12 Market St", TestFixtures.BERLIN, OpeningHours.ALL_DAY);
        closed = new Restaurant(2L, "Night Noodles", "9 Harbor Rd", TestFixtures.BERLIN,
                new OpeningHours(LocalTime.of(18, 0), LocalTime.of(23, 0)));
    }

    @Test
    void listsRestaurantsWithOpenNowFlag() throws Exception {
        when(catalog.restaurants()).thenReturn(List.of(open, closed));

        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Plov House"))
                .andExpect(jsonPath("$[0].address").value("12 Market St"))
                .andExpect(jsonPath("$[0].openNow").value(true))
                .andExpect(jsonPath("$[1].name").value("Night Noodles"))
                .andExpect(jsonPath("$[1].openNow").value(false));
    }

    @Test
    void returnsRestaurantDetails() throws Exception {
        when(catalog.findRestaurant(2L)).thenReturn(closed);

        mockMvc.perform(get("/api/restaurants/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Night Noodles"))
                .andExpect(jsonPath("$.timeZone").value("Europe/Berlin"))
                .andExpect(jsonPath("$.opens").value("18:00:00"))
                .andExpect(jsonPath("$.closes").value("23:00:00"))
                .andExpect(jsonPath("$.openNow").value(false));
    }

    @Test
    void unknownRestaurantIsNotFoundProblem() throws Exception {
        when(catalog.findRestaurant(999L)).thenThrow(new NotFoundException("Restaurant", 999L));

        mockMvc.perform(get("/api/restaurants/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value(endsWith("/not-found")))
                .andExpect(jsonPath("$.resource").value("Restaurant"));
    }

    @Test
    void menuShowsPricesAsStringsAndHidesPortions() throws Exception {
        when(catalog.findRestaurant(1L)).thenReturn(open);
        when(catalog.menuOf(1L)).thenReturn(List.of(
                new MenuItem(101L, 1, "Plov", TestFixtures.eur("8.50"), true),
                new MenuItem(103L, 1, "Samsa", TestFixtures.eur("1.90"), false)));

        mockMvc.perform(get("/api/restaurants/1/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(101))
                .andExpect(jsonPath("$[0].name").value("Plov"))
                .andExpect(jsonPath("$[0].price.amount").value("8.50"))
                .andExpect(jsonPath("$[0].available").value(true))
                .andExpect(jsonPath("$[0].portionsLeft").doesNotExist())
                .andExpect(jsonPath("$[1].available").value(false));
    }

    @Test
    void menuOfUnknownRestaurantIsNotFound() throws Exception {
        when(catalog.findRestaurant(999L)).thenThrow(new NotFoundException("Restaurant", 999L));

        mockMvc.perform(get("/api/restaurants/999/menu"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
