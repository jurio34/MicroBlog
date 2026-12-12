package br.com.microblog.microblogX.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends ApiException {
    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }

    /** Token válido, mas o usuário dele não existe mais no banco. */
    public static UnauthorizedException invalidSession() {
        return new UnauthorizedException("Sessão inválida: o usuário deste token não existe mais. Faça login novamente.");
    }
}
