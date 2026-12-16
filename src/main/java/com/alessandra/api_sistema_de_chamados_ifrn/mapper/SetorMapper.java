package com.alessandra.api_sistema_de_chamados_ifrn.mapper;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.SetorResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.models.SetorModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SetorMapper {

    SetorResponseDto toResponse(SetorModel setor);
}
