package com.banking.banking.customer.entity;

import com.banking.banking.customer.domain.exception.InvalidCurpException;
import com.banking.banking.customer.domain.exception.InvalidCustomerDataException;
import com.banking.banking.customer.domain.exception.InvalidEmailException;
import com.banking.banking.customer.domain.exception.InvalidPhoneException;
import com.banking.banking.customer.domain.exception.InvalidRfcException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTest {

    private static final String CURP = "HEGG560427MVZRRL04";
    private static final String RFC = "GODE561231GR8";

    private final Customer customer = new Customer();

    private static Customer create(String email, String phone, String curp, String rfc) {
        return new Customer("Ana", "Prueba", LocalDate.of(1956, 4, 27), email, phone, curp, rfc,
                "Calle 1", "Xalapa", "Veracruz", "91000", "MX", StatusCustomer.ACTIVE,
                LocalDate.now(), LocalDate.now());
    }

    @Test
    void normalizesValidData() {
        Customer created = create(" Ana@Example.COM ", "+52 (228) 123-4567", CURP.toLowerCase(), RFC.toLowerCase());

        assertEquals("ana@example.com", created.getEmail());
        assertEquals("2281234567", created.getPhone());
        assertEquals(CURP, created.getCurp());
        assertEquals(RFC, created.getRfc());
    }

    @Test
    void constructorValidatesEachField() {
        String email = "ana@example.com";
        String phone = "2281234567";
        assertThrows(InvalidEmailException.class, () -> create("ana", phone, CURP, RFC));
        assertThrows(InvalidPhoneException.class, () -> create(email, "123", CURP, RFC));
        assertThrows(InvalidCurpException.class, () -> create(email, phone, "ABC", RFC));
        assertThrows(InvalidRfcException.class, () -> create(email, phone, CURP, "ABC"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "ana", "ana@", "ana@example", "a..b@example.com", ".a@example.com",
            "ana@-example.com", "ana perez@example.com", "ana@@example.com"})
    void rejectsInvalidEmail(String value) {
        assertField("email", assertThrows(InvalidEmailException.class, () -> customer.setEmail(value)));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {" ", "228123456", "22812345678", "0281234567", "+12281234567", "22812345AB"})
    void rejectsInvalidPhone(String value) {
        assertField("phone", assertThrows(InvalidPhoneException.class, () -> customer.setPhone(value)));
    }

    // Formato, longitud, entidad inexistente, fecha inexistente y dígito verificador.
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "1EGG560427MVZRRL04", "HEGG560427MVZRRL0", "HEGG560427MZZRRL04",
            "HEGG560231MVZRRL04", "HEGG560427MVZRRL05"})
    void rejectsInvalidCurp(String value) {
        assertField("curp", assertThrows(InvalidCurpException.class, () -> customer.setCurp(value)));
    }

    // Incluye un RFC de persona moral (12 caracteres) y una fecha inexistente.
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "GOD561231GR8", "GODE561331GR8", "GODE560230GR8", "GODE561231GRZ"})
    void rejectsInvalidRfc(String value) {
        assertField("rfc", assertThrows(InvalidRfcException.class, () -> customer.setRfc(value)));
    }

    private static void assertField(String expected, InvalidCustomerDataException error) {
        assertEquals(expected, error.getField());
    }
}
