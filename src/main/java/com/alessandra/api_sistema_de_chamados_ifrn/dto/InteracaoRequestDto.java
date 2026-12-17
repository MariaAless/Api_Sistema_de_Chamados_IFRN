package com.alessandra.api_sistema_de_chamados_ifrn.dto;

import jakarta.validation.constraints.NotBlank;

public record InteracaoRequestDto(

        @NotBlank String texto) {
}
