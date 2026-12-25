package com.banking.banking.account.service.currency;

import com.banking.banking.account.domain.exception.currency.DuplicateCurrencyException;
import com.banking.banking.account.dto.currency.CreateCurrencyDTO;
import com.banking.banking.account.dto.currency.CurrencyResponseDTO;
import com.banking.banking.account.entity.currency.Currency;
import com.banking.banking.account.mapper.currency.CurrencyMapper;
import com.banking.banking.account.repository.currency.CurrencyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class CreateCurrencyService {

    private final CurrencyRepository currencyRepository;

    public CreateCurrencyService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    @Transactional
    public CurrencyResponseDTO execute(CreateCurrencyDTO dto) {
        // El código se guarda en mayúsculas para que "mxn" y "MXN" no sean dos monedas.
        String code = dto.code().toUpperCase(Locale.ROOT);

        if (currencyRepository.existsByCode(code)) {
            throw new DuplicateCurrencyException(code);
        }

        Currency currency = currencyRepository.saveAndFlush(
                new Currency(code, dto.name().strip(), dto.symbol().strip(), dto.decimalPlaces()));

        return CurrencyMapper.toResponse(currency);
    }
}
