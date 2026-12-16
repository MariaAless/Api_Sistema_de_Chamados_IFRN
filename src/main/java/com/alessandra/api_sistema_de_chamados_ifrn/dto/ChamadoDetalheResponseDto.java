package com.alessandra.api_sistema_de_chamados_ifrn.dto;

import com.alessandra.api_sistema_de_chamados_ifrn.enums.Prioridade;
import com.alessandra.api_sistema_de_chamados_ifrn.enums.Status;


import java.time.LocalDateTime;
import java.util.List;

public record ChamadoDetalheResponseDto(Long id, String titulo, String descricao, String local,
                                       Prioridade prioridade, Status status,
                                       LocalDateTime dataAbertura, LocalDateTime dataFechamento,
                                       String solucao,
                                       Long categoriaId, String categoriaNome,
                                       Long solicitanteId, String solicitanteNome,
                                       Long tecnicoId, String tecnicoNome,
                                       List<InteracaoResponseDto> interacoes) {


}
