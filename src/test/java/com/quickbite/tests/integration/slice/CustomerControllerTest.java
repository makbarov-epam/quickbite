package com.quickbite.tests.integration.slice;

import com.quickbite.customer.Customer;
import com.quickbite.customer.CustomerAddress;
import com.quickbite.customer.CustomerService;
import com.quickbite.customer.web.CustomerController;
import com.quickbite.shared.Address;
import com.quickbite.shared.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {
    static final String CUSTOMER = """
            {"name":"Alice","email":"alice@example.com","phone":"+123456"}""";
    static final String ADDRESS = """
            {"label":"Home","street":"1 Main St","city":"Tashkent","postalCode":"100000","instructions":"3rd floor"}""";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CustomerService customerService;

    private static Customer customer(long id) {
        Customer c = new Customer("Alice", "alice@example.com", "+123456");
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }

    private static CustomerAddress address(Customer c, long id, String label) {
        CustomerAddress a = c.addAddress(label, new Address("1 Main St", "Tashkent", "100000", "3rd floor"));
        ReflectionTestUtils.setField(a, "id", id);
        return a;
    }

    @Test
    void registersCustomer() throws Exception {
        when(customerService.register(any())).thenReturn(customer(7));

        mvc.perform(post("/api/customers").contentType(APPLICATION_JSON).content(CUSTOMER))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/customers/7")))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void rejectsInvalidCustomer() throws Exception {
        mvc.perform(post("/api/customers").contentType(APPLICATION_JSON)
                        .content("""
                                {"name":" ","email":"not-an-email","phone":""}"""))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(customerService);
    }

    @Test
    void rejectsTooLongName() throws Exception {
        mvc.perform(post("/api/customers").contentType(APPLICATION_JSON)
                        .content("{\"name\":\"" + "a".repeat(101) + "\",\"email\":\"a@b.com\",\"phone\":\"1\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(customerService);
    }

    @Test
    void getsCustomer() throws Exception {
        when(customerService.find(7)).thenReturn(customer(7));

        mvc.perform(get("/api/customers/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.phone").value("+123456"));
    }

    @Test
    void unknownCustomerIsNotFound() throws Exception {
        when(customerService.find(99)).thenThrow(new NotFoundException("Customer", 99L));

        mvc.perform(get("/api/customers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.resource").value("Customer"));
    }

    @Test
    void addsAddress() throws Exception {
        Customer c = customer(7);
        when(customerService.addAddress(eq(7L), eq("Home"), any())).thenReturn(address(c, 3, "Home"));

        mvc.perform(post("/api/customers/7/addresses").contentType(APPLICATION_JSON).content(ADDRESS))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/customers/7/addresses/3")))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.city").value("Tashkent"));
    }

    @Test
    void rejectsInvalidAddress() throws Exception {
        mvc.perform(post("/api/customers/7/addresses").contentType(APPLICATION_JSON)
                        .content("""
                                {"label":"","street":"x","city":"y","postalCode":"z"}"""))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(customerService);
    }

    @Test
    void updatesAddress() throws Exception {
        Customer c = customer(7);
        when(customerService.updateAddress(eq(7L), eq(3L), eq("Home"), any())).thenReturn(address(c, 3, "Home"));

        mvc.perform(put("/api/customers/7/addresses/3").contentType(APPLICATION_JSON).content(ADDRESS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.street").value("1 Main St"));
    }

    @Test
    void updatingUnknownAddressIsNotFound() throws Exception {
        when(customerService.updateAddress(eq(7L), eq(9L), any(), any()))
                .thenThrow(new NotFoundException("Address", 9L));

        mvc.perform(put("/api/customers/7/addresses/9").contentType(APPLICATION_JSON).content(ADDRESS))
                .andExpect(status().isNotFound());
    }
}
