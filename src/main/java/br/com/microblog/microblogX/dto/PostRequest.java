package br.com.microblog.microblogX.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostRequest(@NotBlank(message = "O conteúdo do post é obrigatório.")
        @Size(max = 280, message = "O post deve ter no máximo {max} caracteres.") String content) {

}
