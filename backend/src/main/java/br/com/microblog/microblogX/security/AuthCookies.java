package br.com.microblog.microblogX.security;

import java.util.Arrays;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Cria, lê e apaga o cookie que carrega o JWT.
 * <p>
 * HttpOnly: JavaScript nenhum consegue ler o token (protege contra roubo via XSS).
 * SameSite=Strict: o navegador não envia o cookie em requisições vindas de outros sites (protege contra CSRF).
 * Secure: só trafega em HTTPS. Desligado por padrão para funcionar em http://localhost;
 * em produção defina {@code jwt.cookie-secure=true}.
 */
@Component
public class AuthCookies {

    public static final String NAME = "access_token";
    private static final String PATH = "/api";

    @Value("${jwt.cookie-secure:false}")
    private boolean secure;

    public ResponseCookie create(String token) {
        return base(token).maxAge(TokenConfig.TOKEN_TTL).build();
    }

    public ResponseCookie clear() {
        return base("").maxAge(0).build();
    }

    public Optional<String> read(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return Optional.empty();
        return Arrays.stream(cookies)
                .filter(c -> NAME.equals(c.getName()))
                .map(Cookie::getValue)
                .filter(v -> !v.isBlank())
                .findFirst();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path(PATH);
    }
}
