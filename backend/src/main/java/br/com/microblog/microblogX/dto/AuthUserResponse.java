package br.com.microblog.microblogX.dto;

/** Dados do usuário logado, devolvidos por /login e /me. O token vai no cookie, nunca no corpo. */
public record AuthUserResponse(
    Long id, String username
) {}
