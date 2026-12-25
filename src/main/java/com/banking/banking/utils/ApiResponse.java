package com.banking.banking.utils;

/** Sobre común de las respuestas correctas. Los errores no lo usan: responden con ProblemDetail. */
public record ApiResponse<T>(T data) {
}
