package br.com.microblog.microblogX.config;

import br.com.microblog.microblogX.exception.ForbiddenOperationException;
import br.com.microblog.microblogX.exception.UnauthorizedException;
import br.com.microblog.microblogX.security.AuthCookies;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Erros dos filtros de segurança acontecem antes do DispatcherServlet, então o
 * {@code @RestControllerAdvice} não os vê. Aqui eles são repassados ao
 * HandlerExceptionResolver do Spring MVC para gerar o mesmo {@code ApiError}.
 */
@Component
public class SecurityExceptionHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final HandlerExceptionResolver resolver;
    private final AuthCookies authCookies;

    public SecurityExceptionHandler(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver,
                                    AuthCookies authCookies) {
        this.resolver = resolver;
        this.authCookies = authCookies;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) {
        String message = authCookies.read(request).isPresent()
                ? "Sessão inválida ou expirada. Faça login novamente."
                : "Autenticação necessária. Faça login para continuar.";
        resolver.resolveException(request, response, null, new UnauthorizedException(message));
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) {
        resolver.resolveException(request, response, null,
                new ForbiddenOperationException("Você não tem permissão para acessar este recurso."));
    }
}
