package br.com.microblog.microblogX.config;

import br.com.microblog.microblogX.exception.ForbiddenOperationException;
import br.com.microblog.microblogX.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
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

    public SecurityExceptionHandler(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        String message = (header != null && header.startsWith("Bearer "))
                ? "Token inválido ou expirado. Faça login novamente para obter um novo token."
                : "Autenticação necessária. Envie o header 'Authorization: Bearer <token>'.";
        resolver.resolveException(request, response, null, new UnauthorizedException(message));
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) {
        resolver.resolveException(request, response, null,
                new ForbiddenOperationException("Você não tem permissão para acessar este recurso."));
    }
}
