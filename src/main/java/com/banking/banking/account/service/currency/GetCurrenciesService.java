package com.banking.banking.account.service.currency;

import com.banking.banking.account.dto.currency.CurrencyResponseDTO;
import com.banking.banking.account.entity.currency.Currency;
import com.banking.banking.account.mapper.currency.CurrencyMapper;
import com.banking.banking.account.repository.currency.CurrencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetCurrenciesService {

    private final CurrencyRepository currencyRepository;

    public List<CurrencyResponseDTO> execute() {
        List<Currency> currencies = currencyRepository.findAll();

        List<CurrencyResponseDTO> response = new ArrayList<>();

        for (Currency item : currencies) {
            response.add(CurrencyMapper.toResponse(item));
        }

        return response;
    }
}
