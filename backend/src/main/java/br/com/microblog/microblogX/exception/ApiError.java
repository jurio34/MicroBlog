package br.com.microblog.microblogX.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/**
 * Formato padrão de todas as respostas de erro da API.
 *
 * @param timestamp momento do erro (UTC)
 * @param status    código HTTP
 * @param error     descrição curta do status (ex.: "Not Found")
 * @param message   mensagem legível explicando o problema
 * @param path      rota que gerou o erro
 * @param fields    erros por campo (apenas em falhas de validação)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldError> fields
) {
    public record FieldError(String field, String message) {}
}
