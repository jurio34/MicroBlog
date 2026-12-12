package br.com.microblog.microblogX.exception;

import org.springframework.http.HttpStatus;

/**
 * Base de todas as exceções de negócio da API. Cada subclasse define o status HTTP
 * correspondente; o {@link GlobalExceptionHandler} converte em {@link ApiError}.
 */
public abstract class ApiException extends RuntimeException {
    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
