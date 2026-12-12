package br.com.microblog.microblogX.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "O username é obrigatório.")
    @Size(min = 3, max = 30, message = "O username deve ter entre {min} e {max} caracteres.") String username,
    @NotBlank(message = "O email é obrigatório.")
    @Email(message = "Informe um email em formato válido.") String email,
    @NotBlank(message = "A senha é obrigatória.")
    @Size(min = 6, max = 72, message = "A senha deve ter entre {min} e {max} caracteres.") String password
) {}
