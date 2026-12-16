package com.alessandra.api_sistema_de_chamados_ifrn.mapper;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoDetalheResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.models.ChamadoModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {InteracaoMapper.class}
)
public interface ChamadoMapper {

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
}
