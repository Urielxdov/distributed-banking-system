package com.banking.banking.customer.controller;

import com.banking.banking.customer.entity.Customer;
import com.banking.banking.customer.entity.StatusCustomer;
import com.banking.banking.customer.repository.CustomerRepository;
import com.banking.banking.customer.infrastructure.CustomerConfiguration;
import com.banking.banking.customer.service.CreateCustomerService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@Import({CustomerConfiguration.class, CreateCustomerService.class})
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
                .andExpect(jsonPath("$.data.email").value("ana@example.com"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.curp").doesNotExist());
    }

    @Test
    void returnsBadRequestForInvalidData() throws Exception {
        postCustomer(VALID.replace("Ana@Example.com", "ana"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.email").exists());

        verify(customerRepository, never()).saveAndFlush(any());
    }

    @Test
    void returnsConflictForDuplicateEmail() throws Exception {
        when(customerRepository.existsByEmail("ana@example.com")).thenReturn(true);

        postCustomer(VALID)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.email").exists());

        verify(customerRepository, never()).saveAndFlush(any());
    }

    @Test
    void returnsConflictForDuplicateCurp() throws Exception {
        when(customerRepository.existsByCurp("HEGG560427MVZRRL04")).thenReturn(true);

        postCustomer(VALID)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.curp").exists());
    }

    @Test
    void returnsConflictForDuplicateRfc() throws Exception {
        when(customerRepository.existsByRfc("GODE561231GR8")).thenReturn(true);

        postCustomer(VALID)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.rfc").exists());

        verify(customerRepository, never()).saveAndFlush(any());
    }

    private static Customer customer() {
        return new Customer("Ana", "Prueba", LocalDate.of(1956, 4, 27), "ana@example.com", "2281234567",
                "HEGG560427MVZRRL04", "GODE561231GR8", null, null, null, null, "MX");
    }

    private ResultActions patchCustomer(UUID id, String body) throws Exception {
        return mockMvc.perform(patch("/api/customer/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void updatesOnlyTheSentFields() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer()));
        when(customerRepository.saveAndFlush(any(Customer.class))).thenAnswer(call -> call.getArgument(0));

        patchCustomer(id, """
                {"firstName": "Laura", "email": "Laura@Example.com", "phone": "+52 (228) 111-2233"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Laura"))
                .andExpect(jsonPath("$.data.email").value("laura@example.com"))
                .andExpect(jsonPath("$.data.lastName").value("Prueba"));

        ArgumentCaptor<Customer> saved = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).saveAndFlush(saved.capture());
        assertEquals("2281112233", saved.getValue().getPhone());
        assertEquals("MX", saved.getValue().getCountry());
        assertEquals("HEGG560427MVZRRL04", saved.getValue().getCurp());
    }

    @Test
    void updateRejectsRequestWithoutData() throws Exception {
        UUID id = UUID.randomUUID();

        patchCustomer(id, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.update").exists());
        patchCustomer(id, "{\"firstName\": null, \"email\": null}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.update").exists());

        verify(customerRepository, never()).findById(any());
        verify(customerRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateIgnoresNullAndUnchangedFields() throws Exception {
        UUID id = UUID.randomUUID();
        Customer current = customer();
        current.setUpdatedAt(LocalDateTime.of(2020, 1, 1, 0, 0));
        when(customerRepository.findById(id)).thenReturn(Optional.of(current));
        // Si se comparara contra la base en vez de contra el valor actual, esto sería un falso duplicado.
        when(customerRepository.existsByEmail("ana@example.com")).thenReturn(true);

        patchCustomer(id, """
                {"firstName": "Ana", "email": "ANA@example.com", "phone": "(228) 123-4567", "lastName": null}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Ana"));

        verify(customerRepository, never()).saveAndFlush(any());
        assertEquals(LocalDateTime.of(2020, 1, 1, 0, 0), current.getUpdatedAt());
    }

    @Test
    void updateOnlyChangesDifferingFields() throws Exception {
        UUID id = UUID.randomUUID();
        Customer current = customer();
        current.setUpdatedAt(LocalDateTime.of(2020, 1, 1, 0, 0));
        when(customerRepository.findById(id)).thenReturn(Optional.of(current));
        when(customerRepository.saveAndFlush(any(Customer.class))).thenAnswer(call -> call.getArgument(0));

        patchCustomer(id, "{\"firstName\": \"Ana\", \"city\": \"Xalapa\"}").andExpect(status().isOk());

        assertEquals("Xalapa", current.getCity());
        assertEquals(LocalDate.now(), current.getUpdatedAt().toLocalDate());
    }

    @Test
    void updateReturnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        patchCustomer(id, "{\"firstName\": \"Laura\"}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void deleteDeactivatesCustomerInsteadOfRemovingIt() throws Exception {
        UUID id = UUID.randomUUID();
        Customer current = customer();
        current.setUpdatedAt(LocalDateTime.of(2020, 1, 1, 0, 0));
        when(customerRepository.findById(id)).thenReturn(Optional.of(current));
        when(customerRepository.saveAndFlush(any(Customer.class))).thenAnswer(call -> call.getArgument(0));

        mockMvc.perform(delete("/api/customer/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"))
                .andExpect(jsonPath("$.data.email").value("ana@example.com"));

        assertEquals(StatusCustomer.INACTIVE, current.getStatus());
        assertEquals(LocalDate.now(), current.getUpdatedAt().toLocalDate());
        verify(customerRepository).saveAndFlush(current);
    }

    @Test
    void deleteIsIdempotentForInactiveCustomer() throws Exception {
        UUID id = UUID.randomUUID();
        Customer current = customer();
        current.setStatus(StatusCustomer.INACTIVE);
        current.setUpdatedAt(LocalDateTime.of(2020, 1, 1, 0, 0));
        when(customerRepository.findById(id)).thenReturn(Optional.of(current));

        mockMvc.perform(delete("/api/customer/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));

        verify(customerRepository, never()).saveAndFlush(any());
        assertEquals(LocalDateTime.of(2020, 1, 1, 0, 0), current.getUpdatedAt());
    }

    @Test
    void deleteReturnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/customer/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void inactiveCustomerCanBeReactivatedWithPatch() throws Exception {
        UUID id = UUID.randomUUID();
        Customer current = customer();
        current.setStatus(StatusCustomer.INACTIVE);
        when(customerRepository.findById(id)).thenReturn(Optional.of(current));
        when(customerRepository.saveAndFlush(any(Customer.class))).thenAnswer(call -> call.getArgument(0));

        patchCustomer(id, "{\"status\": \"ACTIVE\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void updateRejectsInvalidData() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer()));

        patchCustomer(id, "{\"phone\": \"123\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.phone").exists());

        verify(customerRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateReturnsConflictForDuplicateEmail() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer()));
        when(customerRepository.existsByEmail("otro@example.com")).thenReturn(true);

        patchCustomer(id, "{\"email\": \"otro@example.com\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.email").exists());
        verify(customerRepository, never()).saveAndFlush(any());
    }

    private ResultActions search(String name, String value) throws Exception {
        return mockMvc.perform(get("/api/customer/search").param(name, value));
    }

    @Test
    void searchesByEachCriterion() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer()));
        when(customerRepository.findByCurp("HEGG560427MVZRRL04")).thenReturn(Optional.of(customer()));
        when(customerRepository.findByRfc("GODE561231GR8")).thenReturn(Optional.of(customer()));
        when(customerRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(customer()));

        search("id", id.toString()).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        search("curp", "hegg560427mvzrrl04").andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        search("rfc", "gode561231gr8").andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        search("email", "ANA@example.com").andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].email").value("ana@example.com"));
    }

    @Test
    void returnsEmptyListWhenNothingMatches() throws Exception {
        search("email", "nadie@example.com").andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void rejectsInvalidSearch() throws Exception {
        mockMvc.perform(get("/api/customer/search")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/customer/search").param("rfc", "GODE561231GR8").param("email", "ana@example.com"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.search").exists());
        search("id", "abc").andExpect(status().isBadRequest());
        search("curp", "ABC").andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.curp").exists());
    }
}
