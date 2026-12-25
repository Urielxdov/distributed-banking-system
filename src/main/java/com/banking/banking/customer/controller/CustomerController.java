package com.banking.banking.customer.controller;

import com.banking.banking.customer.dto.CreateCustomerDTO;
import com.banking.banking.customer.dto.CustomerResponseDTO;
import com.banking.banking.customer.dto.CustomerSearchDTO;
import com.banking.banking.customer.dto.UpdateCustomerDTO;
import com.banking.banking.customer.service.CreateCustomerService;
import com.banking.banking.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final CreateCustomerService createCustomerService;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponseDTO create(@RequestBody CreateCustomerDTO request) {
        return createCustomerService.execute(request);
    }

    @PatchMapping("/{id}")
    public CustomerResponseDTO update(@PathVariable UUID id, @RequestBody UpdateCustomerDTO request) {
        return customerService.update(id, request);
    }

    /** Baja lógica: deja al cliente en INACTIVE, nunca lo elimina. */
    @DeleteMapping("/{id}")
    public CustomerResponseDTO deactivate(@PathVariable UUID id) {
        return customerService.deactivate(id);
    }

    @GetMapping("/search")
    public List<CustomerResponseDTO> search(@ModelAttribute CustomerSearchDTO criteria) {
        return customerService.search(criteria);
    }
}
