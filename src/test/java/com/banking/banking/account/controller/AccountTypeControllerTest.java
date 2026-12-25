package com.banking.banking.account.controller;

import com.banking.banking.account.controller.accounttype.AccountTypeController;
import com.banking.banking.account.entity.accounttype.AccountTypeCode;
import com.banking.banking.account.entity.accounttype.AccountTypes;
import com.banking.banking.account.repository.accounttype.AccountTypesRepository;
import com.banking.banking.account.service.accounttype.CreateAccountTypeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Repositorio simulado: en la base real los tres códigos ya existen desde el arranque, así que no
 * habría forma de probar un alta correcta.
 */
@WebMvcTest(AccountTypeController.class)
@Import(CreateAccountTypeService.class)
class AccountTypeControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private AccountTypesRepository repository;

    private ResultActions create(AccountTypeCode code) throws Exception {
        return mockMvc.perform(post("/api/account-type/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code": "%s", "name": "Nombre", "description": "Descripción",
                         "minimunBalance": 100, "allowsOverdraft": true}
                        """.formatted(code)));
    }

    @ParameterizedTest
    @EnumSource(AccountTypeCode.class)
    void creaCadaTipoDeCuenta(AccountTypeCode code) throws Exception {
        when(repository.saveAndFlush(any(AccountTypes.class))).thenAnswer(call -> call.getArgument(0));

        create(code)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Nombre"))
                .andExpect(jsonPath("$.data.minimumBalance").value(100))
                .andExpect(jsonPath("$.data.allowsOverdraft").value(true));
    }

    @Test
    void rechazaUnCodigoRepetido() throws Exception {
        when(repository.findByCode(AccountTypeCode.SAVINGS)).thenReturn(Optional.of(new AccountTypes()));

        create(AccountTypeCode.SAVINGS).andExpect(status().isConflict());
    }

    @Test
    void rechazaUnCuerpoVacio() throws Exception {
        mockMvc.perform(post("/api/account-type/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"allowsOverdraft\": false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.code").exists())
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.minimunBalance").exists());
    }

    @Test
    void rechazaUnSaldoMinimoNegativo() throws Exception {
        mockMvc.perform(post("/api/account-type/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "SAVINGS", "name": "Nombre", "minimunBalance": -1, "allowsOverdraft": false}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.minimunBalance").exists());
    }
}
