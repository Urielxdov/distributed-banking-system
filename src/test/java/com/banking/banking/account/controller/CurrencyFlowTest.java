package com.banking.banking.account.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Endpoints de moneda contra PostgreSQL. Cada prueba se revierte al terminar. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CurrencyFlowTest {

    @Autowired private MockMvc mockMvc;

    private ResultActions create(String code, String name, String symbol, int decimals) throws Exception {
        return mockMvc.perform(post("/api/currency/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code": "%s", "name": "%s", "symbol": "%s", "decimalPlaces": %d}
                        """.formatted(code, name, symbol, decimals)));
    }

    private String createXts() throws Exception {
        String body = create("xts", "  Moneda de prueba ", "T", 2)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code").value("XTS"))
                .andExpect(jsonPath("$.data.name").value("Moneda de prueba"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.data.currencyId");
    }

    @Test
    void rechazaCodigoRepetidoSinImportarMayusculas() throws Exception {
        createXts();

        create("XTS", "Otra", "T", 2).andExpect(status().isConflict());
    }

    @ParameterizedTest
    @CsvSource({
            "XT,   Nombre, T,      2",
            "X1S,  Nombre, T,      2",
            "XTS,  '',     T,      2",
            "XTS,  Nombre, '',     2",
            "XTS,  Nombre, ABCDEF, 2",
            "XTS,  Nombre, T,      -1",
            "XTS,  Nombre, T,      5"
    })
    void rechazaDatosInvalidos(String code, String name, String symbol, int decimals) throws Exception {
        create(code, name, symbol, decimals).andExpect(status().isBadRequest());
    }

    @Test
    void listaLasMonedas() throws Exception {
        createXts();

        mockMvc.perform(get("/api/currency"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.currencies[?(@.code == 'XTS')]").isNotEmpty());
    }

    @Test
    void buscaPorCodigoYPorId() throws Exception {
        String id = createXts();

        mockMvc.perform(get("/api/currency").param("code", "xts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.currencyId").value(id));
        mockMvc.perform(get("/api/currency").param("currencyId", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("XTS"));
        // Con los dos parámetros manda el id.
        mockMvc.perform(get("/api/currency").param("currencyId", id).param("code", "zzz"))
                .andExpect(status().isOk());
    }

    @Test
    void responde404O400SegunElCaso() throws Exception {
        mockMvc.perform(get("/api/currency").param("code", "zzz")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/currency").param("currencyId", UUID.randomUUID().toString()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/currency").param("currencyId", "abc")).andExpect(status().isBadRequest());
    }
}
