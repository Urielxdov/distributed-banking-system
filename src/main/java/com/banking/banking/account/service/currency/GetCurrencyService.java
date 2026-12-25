package com.banking.banking.account.service.currency;

import com.banking.banking.account.domain.exception.currency.CurrencyNotFoundException;
import com.banking.banking.account.dto.currency.CurrencyResponseDTO;
import com.banking.banking.account.entity.currency.Currency;
import com.banking.banking.account.mapper.currency.CurrencyMapper;
import com.banking.banking.account.repository.currency.CurrencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetCurrencyService {

    private final CurrencyRepository currencyRepository;

    public CurrencyResponseDTO findById(UUID currencyId) {
        Currency currency = currencyRepository.findById(currencyId)
                .orElseThrow(() -> new CurrencyNotFoundException(currencyId));

        return CurrencyMapper.toResponse(currency);
    }

    public CurrencyResponseDTO findByCode(String code) {
        // Los códigos se guardan en mayúsculas, así "mxn" también encuentra "MXN".
        String normalized = code.toUpperCase(Locale.ROOT);

        Currency currency = currencyRepository.findByCode(normalized)
                .orElseThrow(() -> new CurrencyNotFoundException(normalized));

        return CurrencyMapper.toResponse(currency);
    }
}
