package com.alessandra.api_sistema_de_chamados_ifrn.mapper;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoDetalheResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.models.ChamadoModel;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {InteracaoMapper.class}
)
public interface ChamadoMapper {


    List<ChamadoResponseDto> toResponseList(List<ChamadoModel> chamados);


    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNome", source = "categoria.nome")
    @Mapping(target = "solicitanteId", source = "solicitante.id")
    @Mapping(target = "solicitanteNome", source = "solicitante.nome")
    @Mapping(target = "tecnicoId", source = "tecnico.id")
    @Mapping(target = "tecnicoNome", source = "tecnico.nome")
    ChamadoResponseDto toResponse(ChamadoModel chamado);


    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNome", source = "categoria.nome")
    @Mapping(target = "solicitanteId", source = "solicitante.id")
    @Mapping(target = "solicitanteNome", source = "solicitante.nome")
    @Mapping(target = "tecnicoId", source = "tecnico.id")
    @Mapping(target = "tecnicoNome", source = "tecnico.nome")
    ChamadoDetalheResponseDto toDetalheResponse(ChamadoModel chamado);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataAbertura", ignore = true)
    @Mapping(target = "dataFechamento", ignore = true)
    @Mapping(target = "solucao", ignore = true)
    @Mapping(target = "solicitante", ignore = true)
    @Mapping(target = "tecnico", ignore = true)
    @Mapping(target = "interacoes", ignore = true)
    ChamadoModel toEntity(ChamadoRequestDto request);
}
