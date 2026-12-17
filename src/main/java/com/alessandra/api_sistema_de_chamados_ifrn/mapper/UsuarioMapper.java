package com.alessandra.api_sistema_de_chamados_ifrn.mapper;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.UsuarioRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.UsuarioResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.models.UsuarioModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    List<UsuarioResponseDto> toResponseList(List<UsuarioModel> usuarios);


    @Mapping(target = "setorId", source = "setor.id")
    @Mapping(target = "setorSigla", source = "setor.sigla")
    UsuarioResponseDto toResponse(UsuarioModel usuario);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "senha", ignore = true)
    UsuarioModel toEntity(UsuarioRequestDto request);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "senha", ignore = true)
    void updateEntity(UsuarioRequestDto request, @MappingTarget UsuarioModel usuario);

}
