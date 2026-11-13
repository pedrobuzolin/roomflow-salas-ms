package br.com.roomflow.salas_ms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CadastroSalaDto(
        @NotBlank
        String nome,
        @Positive
        @NotNull
        Integer capacidade) {
}
