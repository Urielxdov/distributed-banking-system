package com.banking.banking.account.controller;

import com.banking.banking.account.domain.exception.DuplicateCustomerException;
import com.banking.banking.account.domain.exception.InvalidCustomerDataException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = CustomerController.class)
public class CustomerExceptionHandler {

    @ExceptionHandler
    public ProblemDetail handleInvalidData(InvalidCustomerDataException error) {
        return problem(HttpStatus.BAD_REQUEST, error.getMessage(), error.getField());
    }

    @ExceptionHandler
    public ProblemDetail handleDuplicate(DuplicateCustomerException error) {
        return problem(HttpStatus.CONFLICT, error.getMessage(), error.getField());
    }

    /** Rechazos de la base: altas simultáneas repetidas o textos más largos que la columna. */
    @ExceptionHandler
    public ProblemDetail handleIntegrity(DataIntegrityViolationException error) {
        if (error.getCause() instanceof ConstraintViolationException violation
                && violation.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ya existe un cliente con ese correo o CURP");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Algún dato no es válido o supera la longitud permitida");
    }

    private static ProblemDetail problem(HttpStatus status, String detail, String field) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("field", field);
        return problem;
    }
}
