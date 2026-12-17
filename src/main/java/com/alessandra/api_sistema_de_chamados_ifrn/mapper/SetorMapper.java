package com.alessandra.api_sistema_de_chamados_ifrn.mapper;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.SetorResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.SetorRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.models.SetorModel;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SetorMapper {

    SetorResponseDto toResponse(SetorModel setor);
    SetorModel toModel(SetorRequestDto dto);

    void updateModel(SetorRequestDto dto, @MappingTarget SetorModel setor);

}
