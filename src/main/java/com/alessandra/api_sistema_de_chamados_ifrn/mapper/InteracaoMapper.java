package com.alessandra.api_sistema_de_chamados_ifrn.mapper;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.InteracaoResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.models.InteracaoModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InteracaoMapper {
    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "autorNome", source = "autor.nome")
    InteracaoResponseDto toResponse(InteracaoModel interacao);

}
