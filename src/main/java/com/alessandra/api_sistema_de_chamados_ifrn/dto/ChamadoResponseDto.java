package com.alessandra.api_sistema_de_chamados_ifrn.dto;

import com.alessandra.api_sistema_de_chamados_ifrn.enums.Prioridade;
import com.alessandra.api_sistema_de_chamados_ifrn.enums.Status;


import java.time.LocalDateTime;

public record ChamadoResponseDto(
        Long id, String titulo, String local,
        Prioridade prioridade, Status status,
        LocalDateTime dataAbertura,
        Long categoriaId, String categoriaNome,
        Long solicitanteId, String solicitanteNome,
        Long tecnicoId, String tecnicoNome
) {

}
