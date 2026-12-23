package com.banking.banking.account.controller;

import com.banking.banking.account.dto.CreateCustomerDTO;
import com.banking.banking.account.dto.CustomerResponseDTO;
import com.banking.banking.account.dto.CustomerSearchDTO;
import com.banking.banking.account.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponseDTO create(@RequestBody CreateCustomerDTO request) {
        return customerService.create(request);
    }

    @GetMapping("/search")
    public List<CustomerResponseDTO> search(@ModelAttribute CustomerSearchDTO criteria) {
        return customerService.search(criteria);
    }
}
