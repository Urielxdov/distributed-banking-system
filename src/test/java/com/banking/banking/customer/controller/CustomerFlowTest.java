package com.banking.banking.customer.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Endpoints de cliente contra PostgreSQL. Cada prueba se revierte al terminar. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerFlowTest {

    private static final String VALID = """
            {"firstName": "Ana", "lastName": "Prueba", "birthDate": "1990-01-01",
             "email": "Flujo@Prueba.test", "phone": "2281234567",
             "curp": "TECC900101MVZRRL03", "rfc": "TECC900101AA1", "country": "MX"}
            """;

    @Autowired private MockMvc mockMvc;

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post("/api/customer/create").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String createValid() throws Exception {
        String body = create(VALID)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("flujo@prueba.test"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.data.clientId");
    }

    @Test
    void rechazaUnClienteRepetido() throws Exception {
        createValid();

        create(VALID).andExpect(status().isConflict());
    }

    @Test
    void rechazaUnCuerpoVacio() throws Exception {
        create("{}").andExpect(status().isBadRequest());
    }

    @Test
    void buscaPorCadaCriterio() throws Exception {
        String id = createValid();
        String[][] criteria = {
                {"id", id}, {"curp", "tecc900101mvzrrl03"}, {"rfc", "TECC900101AA1"}, {"email", "flujo@prueba.test"}};

        for (String[] criterion : criteria) {
            mockMvc.perform(get("/api/customer/search").param(criterion[0], criterion[1]))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].clientId").value(id));
        }
    }

    @Test
    void actualizaDaDeBajaYReactiva() throws Exception {
        String id = createValid();

        mockMvc.perform(patch("/api/customer/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"firstName\": \"Berta\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Berta"));
        mockMvc.perform(delete("/api/customer/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
        mockMvc.perform(patch("/api/customer/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"ACTIVE\"}"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void responde404SiNoExiste() throws Exception {
        mockMvc.perform(delete("/api/customer/{id}", UUID.randomUUID())).andExpect(status().isNotFound());
    }
}
