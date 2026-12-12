package br.com.microblog.microblogX.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.microblog.microblogX.dto.AuthUserResponse;
import br.com.microblog.microblogX.dto.LoginRequest;
import br.com.microblog.microblogX.dto.RegisterRequest;
import br.com.microblog.microblogX.dto.RegisterResponse;
import br.com.microblog.microblogX.security.AuthCookies;
import br.com.microblog.microblogX.security.JWTUserData;
import br.com.microblog.microblogX.service.AuthService;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @Autowired
    private AuthCookies authCookies;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /** Autentica e devolve o JWT num cookie HttpOnly. O corpo traz só os dados do usuário. */
    @PostMapping("/login")
    public ResponseEntity<AuthUserResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthService.LoginResult result = authService.login(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authCookies.create(result.token()).toString())
                .body(result.user());
    }

    /** Apaga o cookie. Precisa ser feito pelo servidor, já que o JavaScript não enxerga cookies HttpOnly. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, authCookies.clear().toString())
                .build();
    }

    /** Diz ao frontend quem está logado (ele não consegue ler o cookie). 401 se ninguém estiver. */
    @GetMapping("/me")
    public AuthUserResponse me(@AuthenticationPrincipal JWTUserData user) {
        return new AuthUserResponse(user.userId(), user.username());
    }
}
