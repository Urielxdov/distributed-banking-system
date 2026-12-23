package com.banking.banking.account.controller;

import com.banking.banking.account.entity.Customer;
import com.banking.banking.account.entity.StatusCustomer;
import com.banking.banking.account.repository.CustomerRepository;
import com.banking.banking.account.infrastructure.AccountConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@Import(AccountConfiguration.class)
class CustomerControllerTest {

    private static final String VALID = """
            {"firstName": "Ana", "lastName": "Prueba", "birthDate": "1956-04-27",
             "email": "Ana@Example.com", "phone": "2281234567",
             "curp": "HEGG560427MVZRRL04", "rfc": "GODE561231GR8", "country": "MX"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerRepository customerRepository;

    private ResultActions postCustomer(String body) throws Exception {
        return mockMvc.perform(post("/api/customer/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void createsCustomer() throws Exception {
        when(customerRepository.saveAndFlush(any(Customer.class))).thenAnswer(call -> call.getArgument(0));

        postCustomer(VALID)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.curp").doesNotExist());
    }

    @Test
    void returnsBadRequestForInvalidData() throws Exception {
        postCustomer(VALID.replace("Ana@Example.com", "ana"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.field").value("email"));

        verify(customerRepository, never()).saveAndFlush(any());
    }

    @Test
    void returnsConflictForDuplicateEmail() throws Exception {
        when(customerRepository.existsByEmail("ana@example.com")).thenReturn(true);

        postCustomer(VALID)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.field").value("email"));

        verify(customerRepository, never()).saveAndFlush(any());
    }

    @Test
    void returnsConflictForDuplicateCurp() throws Exception {
        when(customerRepository.existsByCurp("HEGG560427MVZRRL04")).thenReturn(true);

        postCustomer(VALID)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.field").value("curp"));
    }

    private static Customer customer() {
        return new Customer("Ana", "Prueba", LocalDate.of(1956, 4, 27), "ana@example.com", "2281234567",
                "HEGG560427MVZRRL04", "GODE561231GR8", null, null, null, null, "MX",
                StatusCustomer.ACTIVE, LocalDate.now(), LocalDate.now());
    }

    private ResultActions search(String name, String value) throws Exception {
        return mockMvc.perform(get("/api/customer/search").param(name, value));
    }

    @Test
    void searchesByEachCriterion() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer()));
        when(customerRepository.findByCurp("HEGG560427MVZRRL04")).thenReturn(Optional.of(customer()));
        when(customerRepository.findByRfc("GODE561231GR8")).thenReturn(List.of(customer(), customer()));
        when(customerRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(customer()));

        search("id", id.toString()).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        search("curp", "hegg560427mvzrrl04").andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        search("rfc", "gode561231gr8").andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        search("email", "ANA@example.com").andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("ana@example.com"));
    }

    @Test
    void returnsEmptyListWhenNothingMatches() throws Exception {
        search("email", "nadie@example.com").andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void rejectsInvalidSearch() throws Exception {
        mockMvc.perform(get("/api/customer/search")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/customer/search").param("rfc", "GODE561231GR8").param("email", "ana@example.com"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.field").value("search"));
        search("id", "abc").andExpect(status().isBadRequest());
        search("curp", "ABC").andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("curp"));
    }
}
