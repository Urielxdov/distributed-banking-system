package com.banking.banking.account.controller.currency;

import com.banking.banking.account.dto.currency.CreateCurrencyDTO;
import com.banking.banking.account.dto.currency.CurrencyListResponseDTO;
import com.banking.banking.account.dto.currency.CurrencyResponseDTO;
import com.banking.banking.account.service.currency.GetCurrenciesService;
import com.banking.banking.account.service.currency.CreateCurrencyService;
import com.banking.banking.account.service.currency.GetCurrencyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/currency")
@RequiredArgsConstructor
public class CurrencyController {

    private final CreateCurrencyService createCurrencyService;
    private final GetCurrenciesService getCurrenciesService;
    private final GetCurrencyService getCurrencyService;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public CurrencyResponseDTO create(@Valid @RequestBody CreateCurrencyDTO request) {
        return createCurrencyService.execute(request);
    }

    // Solo lista cuando no llega ningún filtro; con ?code o ?currencyId responde get().
    @GetMapping(params = {"!code", "!currencyId"})
    public CurrencyListResponseDTO getAll() {
        return new CurrencyListResponseDTO(getCurrenciesService.execute());
    }

    @GetMapping
    public ResponseEntity<CurrencyResponseDTO> get(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) UUID currencyId
            ) {
        // Si llegan los dos, manda el id porque es el identificador exacto.
        CurrencyResponseDTO currency = currencyId != null
                ? getCurrencyService.findById(currencyId)
                : getCurrencyService.findByCode(code);

        return ResponseEntity.ok(currency);
    }
}
