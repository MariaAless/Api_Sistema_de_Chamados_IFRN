
package com.alessandra.api_sistema_de_chamados_ifrn.service;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.PaginaResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.UsuarioRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.UsuarioResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.enums.TipoUsuario;
import com.alessandra.api_sistema_de_chamados_ifrn.exception.RecursoNaoEncontradoException;
import com.alessandra.api_sistema_de_chamados_ifrn.exception.RegraNegocioException;
import com.alessandra.api_sistema_de_chamados_ifrn.exception.RequisicaoInvalidaException;
import com.alessandra.api_sistema_de_chamados_ifrn.mapper.UsuarioMapper;
import com.alessandra.api_sistema_de_chamados_ifrn.models.SetorModel;
import com.alessandra.api_sistema_de_chamados_ifrn.models.UsuarioModel;
import com.alessandra.api_sistema_de_chamados_ifrn.repository.SetorRepository;
import com.alessandra.api_sistema_de_chamados_ifrn.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final SetorRepository setorRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            SetorRepository setorRepository,
            UsuarioMapper usuarioMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.setorRepository = setorRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;


    }

    @Transactional(readOnly = true)
    public PaginaResponseDto<UsuarioResponseDto> listar(
            String nome, TipoUsuario tipo, Long setorId, Pageable pageable
    ) {
        return PaginaResponseDto.from(
                usuarioRepository
                        .filtrar(padraoLike(nome), tipo, setorId, pageable)
                        .map(usuarioMapper::toResponse)
        );
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDto buscar(Long id) {
        return usuarioMapper.toResponse(buscarModel(id));
    }

    @Transactional
    public UsuarioResponseDto criar(UsuarioRequestDto req) {
        String email = req.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException(
                    "Já existe um usuário com o e-mail " + email
            );
        }

        // Validação de setor condicional ao tipo
        if (req.tipo() == TipoUsuario.TECNICO && req.setorId() == null) {
            throw new RequisicaoInvalidaException("Técnico deve estar vinculado a um setor");
        }
        if (req.tipo() != TipoUsuario.TECNICO && req.setorId() != null) {
            throw new RequisicaoInvalidaException("Apenas técnicos podem ter setor vinculado");
        }

        // Buscar setor apenas se for técnico (evita busca desnecessária)
        SetorModel setor = null;
        if (req.setorId() != null) {
            setor = setorRepository.findById(req.setorId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado: " + req.setorId()));
        }

        UsuarioModel usuario = new UsuarioModel();
        preencher(usuario, req, email, setor); // PASSA O SETOR

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponseDto atualizar(Long id, UsuarioRequestDto req) {
        UsuarioModel usuario = buscarModel(id);
        String email = req.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new RegraNegocioException(
                    "Já existe um usuário com o e-mail " + email
            );
        }

        // Validação de setor condicional ao tipo (igual ao criar)
        if (req.tipo() == TipoUsuario.TECNICO && req.setorId() == null) {
            throw new RequisicaoInvalidaException("Técnico deve estar vinculado a um setor");
        }
        if (req.tipo() != TipoUsuario.TECNICO && req.setorId() != null) {
            throw new RequisicaoInvalidaException("Apenas técnicos podem ter setor vinculado");
        }

        // Buscar setor apenas se for técnico
        SetorModel setor = null;
        if (req.setorId() != null) {
            setor = setorRepository.findById(req.setorId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado: " + req.setorId()));
        }

        preencher(usuario, req, email, setor); // PASSA O SETOR

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    private void preencher(UsuarioModel usuario, UsuarioRequestDto req, String email, SetorModel setor) {
        usuario.setNome(req.nome().trim());
        usuario.setEmail(email);
        usuario.setMatricula(req.matricula().trim());
        usuario.setTipo(req.tipo());
        usuario.setSetor(setor);
        usuario.setSenha(passwordEncoder.encode(req.senha()));
    }

    private UsuarioModel buscarModel(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuário não encontrado: " + id
                ));
    }

    private String padraoLike(String texto) {
        return (texto == null || texto.isBlank())
                ? "%"
                : "%" + texto.trim().toLowerCase() + "%";
    }
}
