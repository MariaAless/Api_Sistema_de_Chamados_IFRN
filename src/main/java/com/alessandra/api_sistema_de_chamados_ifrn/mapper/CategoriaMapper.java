package com.alessandra.api_sistema_de_chamados_ifrn.mapper;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.CategoriaResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.models.CategoriaModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {
    @Mapping(target = "setorId", source = "setor.id")
    @Mapping(target = "setorSigla", source = "setor.sigla")
    CategoriaResponseDto toResponse(CategoriaModel categoria);

}
