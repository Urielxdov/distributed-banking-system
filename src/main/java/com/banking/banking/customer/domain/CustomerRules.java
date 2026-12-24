package com.banking.banking.customer.domain;

import com.banking.banking.customer.domain.exception.InvalidCurpException;
import com.banking.banking.customer.domain.exception.InvalidEmailException;
import com.banking.banking.customer.domain.exception.InvalidPhoneException;
import com.banking.banking.customer.domain.exception.InvalidRfcException;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reglas de dominio del cliente. Cada método devuelve el valor normalizado
 * o lanza la excepción del campo. Los mensajes no incluyen el valor recibido
 * para no exponer datos personales en los logs.
 */
public final class CustomerRules {

    private static final int EMAIL_MAX_LENGTH = 150;

    private static final Pattern EMAIL = Pattern.compile(
            "(?=[^@]{1,64}@)[a-z0-9_%+-]+(\\.[a-z0-9_%+-]+)*"
                    + "@([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,63}");

    /** 10 dígitos, con +52 opcional. */
    private static final Pattern PHONE = Pattern.compile("(?:\\+52)?([2-9]\\d{9})");

    private static final Pattern CURP = Pattern.compile(
            "[A-Z][AEIOUX][A-Z]{2}\\d{6}[HMX]"
                    + "(AS|BC|BS|CC|CL|CM|CS|CH|DF|DG|GT|GR|HG|JC|MC|MN|MS|NT|NL|OC|PL|QT|QR|SP|SL|SR|TC|TS|TL|VZ|YN|ZS|NE)"
                    + "[B-DF-HJ-NP-TV-Z]{3}[A-Z0-9]\\d");

    private static final String CURP_ALPHABET = "0123456789ABCDEFGHIJKLMNÑOPQRSTUVWXYZ";

    /** RFC de persona física: 4 letras, fecha AAMMDD y homoclave. */
    private static final Pattern RFC = Pattern.compile("[A-ZÑ&]{4}\\d{6}[A-Z0-9]{2}[0-9A]");

    private CustomerRules() {
    }

    public static String validateEmail(String value) {
        if (isBlank(value)) {
            throw new InvalidEmailException("El correo es obligatorio");
        }
        String email = value.strip().toLowerCase(Locale.ROOT);
        if (email.length() > EMAIL_MAX_LENGTH) {
            throw new InvalidEmailException("El correo no puede superar " + EMAIL_MAX_LENGTH + " caracteres");
        }
        if (!EMAIL.matcher(email).matches()) {
            throw new InvalidEmailException("El correo no tiene un formato válido (ejemplo: nombre@dominio.com)");
        }
        return email;
    }

    public static String validatePhone(String value) {
        if (isBlank(value)) {
            throw new InvalidPhoneException("El teléfono es obligatorio");
        }
        var matcher = PHONE.matcher(value.replaceAll("[\\s()-]", ""));
        if (!matcher.matches()) {
            throw new InvalidPhoneException("El teléfono debe tener 10 dígitos, con +52 opcional");
        }
        return matcher.group(1);
    }

    public static String validateCurp(String value) {
        if (isBlank(value)) {
            throw new InvalidCurpException("La CURP es obligatoria");
        }
        String curp = value.strip().toUpperCase(Locale.ROOT);
        if (!CURP.matcher(curp).matches()) {
            throw new InvalidCurpException("La CURP debe tener 18 caracteres con el formato oficial");
        }
        // El carácter 17 indica el siglo: dígito hasta 1999, letra desde 2000.
        int century = Character.isDigit(curp.charAt(16)) ? 1900 : 2000;
        if (!hasValidDate(curp, century)) {
            throw new InvalidCurpException("La CURP contiene una fecha de nacimiento inexistente");
        }
        if (curpCheckDigit(curp) != Character.digit(curp.charAt(17), 10)) {
            throw new InvalidCurpException("El dígito verificador de la CURP es incorrecto");
        }
        return curp;
    }

    public static String validateRfc(String value) {
        if (isBlank(value)) {
            throw new InvalidRfcException("El RFC es obligatorio");
        }
        String rfc = value.strip().toUpperCase(Locale.ROOT);
        if (!RFC.matcher(rfc).matches()) {
            throw new InvalidRfcException("El RFC debe tener 13 caracteres con el formato de persona física");
        }
        // El RFC no indica el siglo; con 2000 se acepta el 29 de febrero del año 00.
        if (!hasValidDate(rfc, 2000)) {
            throw new InvalidRfcException("El RFC contiene una fecha inexistente");
        }
        return rfc;
    }

    /** CURP y RFC llevan la fecha AAMMDD en las posiciones 5 a 10. */
    private static boolean hasValidDate(String value, int century) {
        try {
            LocalDate.of(
                    century + Integer.parseInt(value.substring(4, 6)),
                    Integer.parseInt(value.substring(6, 8)),
                    Integer.parseInt(value.substring(8, 10)));
            return true;
        } catch (DateTimeException e) {
            return false;
        }
    }

    private static int curpCheckDigit(String curp) {
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += CURP_ALPHABET.indexOf(curp.charAt(i)) * (18 - i);
        }
        return (10 - sum % 10) % 10;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
