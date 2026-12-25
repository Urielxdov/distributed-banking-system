package com.banking.banking.utils;

import com.banking.banking.account.domain.exception.account.AccountNotFoundException;
import com.banking.banking.account.domain.exception.account.AccountNotOperableException;
import com.banking.banking.account.domain.exception.account.ClosedAccountException;
import com.banking.banking.account.domain.exception.account.IdempotencyKeyReusedException;
import com.banking.banking.account.domain.exception.account.InactiveCustomerException;
import com.banking.banking.account.domain.exception.accountholder.DuplicateAccountHolderException;
import com.banking.banking.account.domain.exception.accounttype.AccountTypeNotFoundException;
import com.banking.banking.account.domain.exception.accounttype.DuplicateAccountTypeException;
import com.banking.banking.account.domain.exception.currency.CurrencyNotFoundException;
import com.banking.banking.account.domain.exception.currency.DuplicateCurrencyException;
import com.banking.banking.customer.domain.exception.CustomerNotFoundException;
import com.banking.banking.customer.domain.exception.DuplicateCustomerException;
import com.banking.banking.customer.domain.exception.InvalidCustomerDataException;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Único punto donde los errores se convierten en respuesta. Todos salen como ProblemDetail
 * (status, title, detail, instance) con timestamp y, cuando se sabe qué campo falló, fields.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({
            AccountNotFoundException.class,
            AccountTypeNotFoundException.class,
            CurrencyNotFoundException.class,
            CustomerNotFoundException.class
    })
    public ProblemDetail handleNotFound(RuntimeException error) {
        return problem(HttpStatus.NOT_FOUND, error.getMessage());
    }

    @ExceptionHandler({
            AccountNotOperableException.class,
            ClosedAccountException.class,
            InactiveCustomerException.class,
            DuplicateAccountHolderException.class,
            DuplicateAccountTypeException.class,
            DuplicateCurrencyException.class
    })
    public ProblemDetail handleConflict(RuntimeException error) {
        return problem(HttpStatus.CONFLICT, error.getMessage());
    }

    @ExceptionHandler
    public ProblemDetail handleReusedKey(IdempotencyKeyReusedException error) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, error.getMessage());
    }

    @ExceptionHandler
    public ProblemDetail handleDuplicateCustomer(DuplicateCustomerException error) {
        return withField(problem(HttpStatus.CONFLICT, error.getMessage()), error.getField(), error.getMessage());
    }

    @ExceptionHandler
    public ProblemDetail handleInvalidCustomer(InvalidCustomerDataException error) {
        return withField(problem(HttpStatus.BAD_REQUEST, error.getMessage()), error.getField(), error.getMessage());
    }

    @ExceptionHandler
    public ProblemDetail handleUnknownSort(PropertyReferenceException error) {
        return problem(HttpStatus.BAD_REQUEST, "No se puede ordenar por " + error.getPropertyName());
    }

    /** Rechazos de la base: altas simultáneas repetidas o textos más largos que la columna. */
    @ExceptionHandler
    public ProblemDetail handleIntegrity(DataIntegrityViolationException error) {
        if (error.getCause() instanceof ConstraintViolationException violation
                && violation.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE) {
            return problem(HttpStatus.CONFLICT, "Ya existe un registro con esos datos");
        }
        return problem(HttpStatus.BAD_REQUEST, "Algún dato no es válido o supera la longitud permitida");
    }

    /** Lo no previsto se registra completo, pero a quien llama no se le muestran detalles internos. */
    @ExceptionHandler
    public ProblemDetail handleUnexpected(Exception error) {
        log.error("Error no controlado", error);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException error, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = error.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (first, second) -> first));

        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Hay datos que no son válidos");
        problem.setProperty("fields", fields);
        return new ResponseEntity<>(problem, headers, status);
    }

    /** Errores que detecta Spring (JSON mal formado, ruta o método inexistente...), con el mismo formato. */
    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problem) {
            problem.setDetail(switch (status.value()) {
                case 400 -> "La petición no es válida";
                case 404 -> "No existe el recurso solicitado";
                case 405 -> "Método no permitido";
                case 415 -> "Tipo de contenido no soportado";
                default -> problem.getDetail();
            });
            problem.setProperty("timestamp", Instant.now());
        }
        return super.createResponseEntity(body, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    private static ProblemDetail withField(ProblemDetail problem, String field, String message) {
        problem.setProperty("fields", Map.of(field, message));
        return problem;
    }
}
