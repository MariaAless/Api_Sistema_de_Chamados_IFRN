package com.alessandra.api_sistema_de_chamados_ifrn.mapper;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.UsuarioResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.models.UsuarioModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    @Mapping(target = "setorId", source = "setor.id")
    @Mapping(target = "setorSigla", source = "setor.sigla")
    UsuarioResponseDto toResponse(UsuarioModel usuario);

}
