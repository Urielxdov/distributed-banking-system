package com.banking.banking.account.controller;

import com.banking.banking.account.entity.account.Account;
import com.banking.banking.account.entity.account.AccountStatus;
import com.banking.banking.account.entity.accounttype.AccountTypeCode;
import com.banking.banking.account.entity.currency.Currency;
import com.banking.banking.account.repository.account.AccountRepository;
import com.banking.banking.account.repository.accounttype.AccountTypesRepository;
import com.banking.banking.account.repository.currency.CurrencyRepository;
import com.banking.banking.customer.entity.Customer;
import com.banking.banking.customer.entity.StatusCustomer;
import com.banking.banking.customer.repository.CustomerRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** De punta a punta contra PostgreSQL. Cada prueba se revierte al terminar. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountFlowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private EntityManager entityManager;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private CurrencyRepository currencyRepository;
    @Autowired private AccountTypesRepository accountTypesRepository;
    @Autowired private AccountRepository accountRepository;

    private Customer holder;
    private Customer other;
    private UUID accountTypeId;
    private UUID currencyId;

    @BeforeEach
    void setUp() {
        holder = customer("titular@prueba.test", "TEAA900101MVZRRL05", "TEAA900101AA1");
        other = customer("otro@prueba.test", "TEBB900101MVZRRL04", "TEBB900101AA1");
        accountTypeId = accountTypesRepository.findByCode(AccountTypeCode.SAVINGS).orElseThrow().getAccountTypeId();
        currencyId = currencyRepository.saveAndFlush(new Currency("XTS", "Moneda de prueba", "¤", (short) 2))
                .getCurrencyId();
    }

    private Customer customer(String email, String curp, String rfc) {
        return customerRepository.saveAndFlush(new Customer("Ana", "Prueba", LocalDate.of(1990, 1, 1), email,
                "2281234567", curp, rfc, null, null, null, null, "MX"));
    }

    private ResultActions createAccount(UUID key, UUID customerId) throws Exception {
        return mockMvc.perform(post("/api/account/create")
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"customerId": "%s", "accountTypeId": "%s", "currencyId": "%s"}
                        """.formatted(customerId, accountTypeId, currencyId)));
    }

    private UUID openAccount() throws Exception {
        String body = createAccount(UUID.randomUUID(), holder.getClientId())
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(JsonPath.read(body, "$.data.accountId"));
    }

    private ResultActions changeStatus(UUID accountId, String newStatus) throws Exception {
        return mockMvc.perform(patch("/api/account/status")
                .param("accountId", accountId.toString())
                .param("status", newStatus));
    }

    private ResultActions close(UUID accountId) throws Exception {
        return mockMvc.perform(delete("/api/account").param("accountId", accountId.toString()));
    }

    private ResultActions addJoint(UUID accountId, UUID customerId) throws Exception {
        return mockMvc.perform(post("/api/account-holder/add-joint")
                .param("accountId", accountId.toString())
                .param("customerId", customerId.toString()));
    }

    /** Escribe lo pendiente y vuelve a leer, para comprobar lo que quedó en la base. */
    private Account reload(UUID accountId) {
        entityManager.flush();
        entityManager.clear();
        return accountRepository.findById(accountId).orElseThrow();
    }

    @Test
    void abreLaCuentaActivaConNumeroDe18Digitos() throws Exception {
        UUID accountId = openAccount();

        Account account = reload(accountId);
        assertTrue(account.getAccountNumber().matches("\\d{18}"));
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        assertEquals(0, account.getBalance().signum());
    }

    @ParameterizedTest
    @EnumSource(AccountTypeCode.class)
    void abreUnaCuentaDeCadaTipo(AccountTypeCode code) throws Exception {
        accountTypeId = accountTypesRepository.findByCode(code).orElseThrow().getAccountTypeId();

        UUID accountId = openAccount();

        assertEquals(code, reload(accountId).getAccountType().getCode());
    }

    @Test
    void laMismaIdempotencyKeyDevuelveLaMismaCuenta() throws Exception {
        UUID key = UUID.randomUUID();
        String first = createAccount(key, holder.getClientId()).andReturn().getResponse().getContentAsString();
        String second = createAccount(key, holder.getClientId()).andReturn().getResponse().getContentAsString();

        assertEquals((String) JsonPath.read(first, "$.data.accountId"), JsonPath.read(second, "$.data.accountId"));
        createAccount(key, other.getClientId()).andExpect(status().isUnprocessableContent());
    }

    @Test
    void noAbreCuentaAUnClienteInactivo() throws Exception {
        holder.setStatus(StatusCustomer.INACTIVE);

        createAccount(UUID.randomUUID(), holder.getClientId()).andExpect(status().isConflict());
    }

    @Test
    void listaLasCuentasDelCliente() throws Exception {
        openAccount();

        mockMvc.perform(get("/api/account").param("customerId", holder.getClientId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page.totalElements").value(1));
        mockMvc.perform(get("/api/account").param("customerId", other.getClientId().toString()))
                .andExpect(jsonPath("$.data.page.totalElements").value(0));
    }

    @Test
    void cambiaElEstadoYAlCerrarGuardaLaFecha() throws Exception {
        UUID accountId = openAccount();

        for (String next : new String[]{"BLOCKED", "FROZEN", "ACTIVE"}) {
            changeStatus(accountId, next).andExpect(status().isNoContent());
            assertEquals(AccountStatus.valueOf(next), reload(accountId).getStatus());
        }

        close(accountId).andExpect(status().isNoContent());
        Account closed = reload(accountId);
        assertEquals(AccountStatus.CLOSED, closed.getStatus());
        assertNotNull(closed.getClosedAt());

        close(accountId).andExpect(status().isNoContent());
        changeStatus(accountId, "ACTIVE").andExpect(status().isConflict());
    }

    @Test
    void rechazaEstadosYCuentasInexistentes() throws Exception {
        changeStatus(openAccount(), "OTRO").andExpect(status().isBadRequest());
        changeStatus(UUID.randomUUID(), "ACTIVE").andExpect(status().isNotFound());
    }

    @Test
    void agregaUnCotitularUnaSolaVez() throws Exception {
        UUID accountId = openAccount();

        addJoint(accountId, other.getClientId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.holderType").value("JOINT"));
        addJoint(accountId, other.getClientId()).andExpect(status().isConflict());
        addJoint(accountId, holder.getClientId()).andExpect(status().isConflict());
    }

    @Test
    void noAgregaCotitularSiElClienteEstaInactivo() throws Exception {
        UUID accountId = openAccount();
        other.setStatus(StatusCustomer.INACTIVE);
        customerRepository.saveAndFlush(other);

        addJoint(accountId, other.getClientId()).andExpect(status().isConflict());
    }

    @Test
    void noAgregaCotitularEnCuentaBloqueadaOCerrada() throws Exception {
        UUID accountId = openAccount();

        changeStatus(accountId, "BLOCKED");
        addJoint(accountId, other.getClientId()).andExpect(status().isConflict());

        close(accountId);
        addJoint(accountId, other.getClientId()).andExpect(status().isConflict());
    }

    @Test
    void responde404SiNoExisteLaCuentaOElCliente() throws Exception {
        addJoint(UUID.randomUUID(), other.getClientId()).andExpect(status().isNotFound());
        addJoint(openAccount(), UUID.randomUUID()).andExpect(status().isNotFound());
    }

    @Test
    void consultaElSaldoDisponible() throws Exception {
        mockMvc.perform(get("/api/account/balance").param("accountId", openAccount().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(0.0));
    }

    @Test
    void losErroresTienenElMismoFormato() throws Exception {
        mockMvc.perform(get("/api/account/balance").param("accountId", UUID.randomUUID().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").exists())
                .andExpect(jsonPath("$.timestamp").exists());
        mockMvc.perform(get("/api/account/balance").param("accountId", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La petición no es válida"))
                .andExpect(jsonPath("$.timestamp").exists());
        mockMvc.perform(get("/api/no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
