package com.alessandra.api_sistema_de_chamados_ifrn.dto;

public record LoginResponseDto(
        String token,
        String tipo,
        String nome,
        String email
) {
}
