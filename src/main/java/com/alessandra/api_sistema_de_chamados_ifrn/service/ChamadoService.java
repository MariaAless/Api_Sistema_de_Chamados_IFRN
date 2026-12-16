package com.alessandra.api_sistema_de_chamados_ifrn.service;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.AssumirRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.CancelarRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoDetalheResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoFiltroDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.ChamadoResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.InteracaoRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.InteracaoResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.PaginaResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.ResolverRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.enums.Prioridade;
import com.alessandra.api_sistema_de_chamados_ifrn.enums.Status;
import com.alessandra.api_sistema_de_chamados_ifrn.enums.TipoUsuario;
import com.alessandra.api_sistema_de_chamados_ifrn.exception.RecursoNaoEncontradoException;
import com.alessandra.api_sistema_de_chamados_ifrn.exception.RegraNegocioException;
import com.alessandra.api_sistema_de_chamados_ifrn.exception.RequisicaoInvalidaException;
import com.alessandra.api_sistema_de_chamados_ifrn.models.CategoriaModel;
import com.alessandra.api_sistema_de_chamados_ifrn.models.ChamadoModel;
import com.alessandra.api_sistema_de_chamados_ifrn.models.InteracaoModel;
import com.alessandra.api_sistema_de_chamados_ifrn.models.UsuarioModel;
import com.alessandra.api_sistema_de_chamados_ifrn.repository.CategoriaRepository;
import com.alessandra.api_sistema_de_chamados_ifrn.repository.ChamadoRepository;
import com.alessandra.api_sistema_de_chamados_ifrn.repository.InteracaoRepository;
import com.alessandra.api_sistema_de_chamados_ifrn.repository.UsuarioRepository;
import com.alessandra.api_sistema_de_chamados_ifrn.mapper.InteracaoMapper;
import com.alessandra.api_sistema_de_chamados_ifrn.mapper.ChamadoMapper;
import com.alessandra.api_sistema_de_chamados_ifrn.security.AuthenticatedUserHelper;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;

@Service
public class ChamadoService {

    // datas limite usadas quando o filtro de período não é informado
    private static final LocalDateTime DATA_MINIMA = LocalDateTime.of(1900, 1, 1, 0, 0);
    private static final LocalDateTime DATA_MAXIMA = LocalDateTime.of(9999, 12, 31, 0, 0);

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final InteracaoRepository interacaoRepository;
    private final  InteracaoMapper interacaoMapper;
    private final ChamadoMapper chamadoMapper;
    private final AuthenticatedUserHelper authenticatedUserHelper;

    public ChamadoService(ChamadoRepository chamadoRepository,
                          UsuarioRepository usuarioRepository,
                          CategoriaRepository categoriaRepository,
                          InteracaoRepository interacaoRepository,
                          InteracaoMapper interacaoMapper,
                          ChamadoMapper chamadoMapper,
                          AuthenticatedUserHelper authenticatedUserHelper
                          ) {
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.interacaoRepository = interacaoRepository;
        this.interacaoMapper=interacaoMapper;
        this.chamadoMapper = chamadoMapper;
        this.authenticatedUserHelper = authenticatedUserHelper;
    }



    @Transactional(readOnly = true)
    public PaginaResponseDto<ChamadoResponseDto> listar(ChamadoFiltroDto f, Pageable pageable) {
        UsuarioModel usuarioLogado = authenticatedUserHelper.getAuthenticatedUser();

        // REGRA DE AUTORIZAÇÃO: cada perfil vê apenas o que pode
        if (usuarioLogado.getTipo() == TipoUsuario.SOLICITANTE) {
            // SOLICITANTE só vê os próprios chamados
            if (f.dataInicio() != null && f.dataFim() != null && f.dataInicio().isAfter(f.dataFim())) {
                throw new RequisicaoInvalidaException("dataInicio não pode ser posterior a dataFim");
            }
            LocalDateTime inicio = f.dataInicio() != null ? f.dataInicio().atStartOfDay() : DATA_MINIMA;
            LocalDateTime fim = f.dataFim() != null ? f.dataFim().plusDays(1).atStartOfDay() : DATA_MAXIMA;

            return PaginaResponseDto.from(chamadoRepository
                    .filtrar(f.status(), f.prioridade(), null, f.categoriaId(),
                            usuarioLogado.getId(), null, inicio, fim, pageable)
                    .map(chamadoMapper::toResponse));
        }

        if (usuarioLogado.getTipo() == TipoUsuario.TECNICO) {
            // TECNICO só vê os chamados do seu setor
            if (usuarioLogado.getSetor() == null) {
                throw new RegraNegocioException("Técnico sem setor vinculado");
            }
            if (f.dataInicio() != null && f.dataFim() != null && f.dataInicio().isAfter(f.dataFim())) {
                throw new RequisicaoInvalidaException("dataInicio não pode ser posterior a dataFim");
            }
            LocalDateTime inicio = f.dataInicio() != null ? f.dataInicio().atStartOfDay() : DATA_MINIMA;
            LocalDateTime fim = f.dataFim() != null ? f.dataFim().plusDays(1).atStartOfDay() : DATA_MAXIMA;

            return PaginaResponseDto.from(chamadoRepository
                    .filtrar(f.status(), f.prioridade(), usuarioLogado.getSetor().getId(), f.categoriaId(),
                            null, null, inicio, fim, pageable)
                    .map(chamadoMapper::toResponse));
        }

        // ADMIN vê todos os chamados
        if (f.dataInicio() != null && f.dataFim() != null && f.dataInicio().isAfter(f.dataFim())) {
            throw new RequisicaoInvalidaException("dataInicio não pode ser posterior a dataFim");
        }
        LocalDateTime inicio = f.dataInicio() != null ? f.dataInicio().atStartOfDay() : DATA_MINIMA;
        LocalDateTime fim = f.dataFim() != null ? f.dataFim().plusDays(1).atStartOfDay() : DATA_MAXIMA;

        return PaginaResponseDto.from(chamadoRepository
                .filtrar(f.status(), f.prioridade(), f.setorId(), f.categoriaId(),
                        f.solicitanteId(), f.tecnicoId(), inicio, fim, pageable)
                .map(chamadoMapper::toResponse));
    }


    @Transactional(readOnly = true)
    public PaginaResponseDto<ChamadoResponseDto> listarDoUsuario(Long usuarioId, Status status,
                                                                 Pageable pageable) {
        UsuarioModel usuarioLogado = authenticatedUserHelper.getAuthenticatedUser();

        // REGRA DE DONO DO RECURSO: usuário só pode listar os próprios chamados
        // (ADMIN pode listar de qualquer um)
        if (usuarioLogado.getTipo() != TipoUsuario.ADMIN && !usuarioLogado.getId().equals(usuarioId)) {
            throw new AccessDeniedException("Você só pode consultar seus próprios chamados");
        }

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado: " + usuarioId);
        }
        return PaginaResponseDto.from(chamadoRepository
                .doUsuario(usuarioId, status, pageable)
                .map(chamadoMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ChamadoDetalheResponseDto detalhar(Long id) {
        ChamadoModel chamado = buscarModel(id);
        UsuarioModel usuarioLogado = authenticatedUserHelper.getAuthenticatedUser();

        // REGRA DE DONO DO RECURSO: SOLICITANTE só vê os próprios chamados
        if (usuarioLogado.getTipo() == TipoUsuario.SOLICITANTE
                && !chamado.getSolicitante().getId().equals(usuarioLogado.getId())) {
            throw new AccessDeniedException("Você não tem permissão para visualizar este chamado");
        }

        // TECNICO só vê chamados do seu setor
        if (usuarioLogado.getTipo() == TipoUsuario.TECNICO) {
            if (usuarioLogado.getSetor() == null
                    || !usuarioLogado.getSetor().getId().equals(chamado.getCategoria().getSetor().getId())) {
                throw new AccessDeniedException("Você não tem permissão para visualizar este chamado");
            }
        }

        return chamadoMapper.toDetalheResponse(chamado);
    }

    @Transactional
    public ChamadoDetalheResponseDto abrir(ChamadoRequestDto req) {
        UsuarioModel usuarioLogado = authenticatedUserHelper.getAuthenticatedUser();

        // REGRA: apenas SOLICITANTE pode abrir chamado
        if (usuarioLogado.getTipo() != TipoUsuario.SOLICITANTE) {
            throw new AccessDeniedException("Apenas usuários do tipo SOLICITANTE podem abrir chamados");
        }

        CategoriaModel categoria = categoriaRepository.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada: " + req.categoriaId()));

        ChamadoModel chamado = new ChamadoModel();
        chamado.setTitulo(req.titulo().trim());
        chamado.setDescricao(req.descricao().trim());
        chamado.setLocal(req.local().trim());
        chamado.setPrioridade(req.prioridade() != null ? req.prioridade() : Prioridade.MEDIA);
        chamado.setStatus(Status.ABERTO);
        chamado.setDataAbertura(LocalDateTime.now());
        chamado.setSolicitante(usuarioLogado); // USA O USUÁRIO LOGADO
        chamado.setCategoria(categoria);
        return chamadoMapper.toDetalheResponse(chamadoRepository.save(chamado));
    }


    @Transactional
    public ChamadoDetalheResponseDto assumir(Long id, AssumirRequestDto req) {
        ChamadoModel chamado = buscarModel(id);
        UsuarioModel usuarioLogado = authenticatedUserHelper.getAuthenticatedUser();

        // REGRA: apenas TECNICO pode assumir
        if (usuarioLogado.getTipo() != TipoUsuario.TECNICO) {
            throw new AccessDeniedException("Apenas técnicos podem assumir chamados");
        }

        exigirStatus(chamado, Status.ABERTO, "assumido");

        // REGRA: técnico não pode assumir chamado de outro setor
        if (usuarioLogado.getSetor() == null
                || !usuarioLogado.getSetor().getId().equals(chamado.getCategoria().getSetor().getId())) {
            throw new AccessDeniedException("Você não pode assumir chamados de outro setor");
        }

        chamado.setTecnico(usuarioLogado); // USA O USUÁRIO LOGADO
        chamado.setStatus(Status.EM_ATENDIMENTO);
        return chamadoMapper.toDetalheResponse(chamadoRepository.save(chamado));
    }

    // regra 4: resolver

    @Transactional
    public ChamadoDetalheResponseDto resolver(Long id, ResolverRequestDto req) {
        ChamadoModel chamado = buscarModel(id);
        UsuarioModel usuarioLogado = authenticatedUserHelper.getAuthenticatedUser();

        // REGRA: apenas TECNICO pode resolver
        if (usuarioLogado.getTipo() != TipoUsuario.TECNICO) {
            throw new AccessDeniedException("Apenas técnicos podem resolver chamados");
        }

        exigirStatus(chamado, Status.EM_ATENDIMENTO, "resolvido");

        // REGRA: somente o técnico atribuído pode resolver
        if (chamado.getTecnico() == null || !chamado.getTecnico().getId().equals(usuarioLogado.getId())) {
            throw new AccessDeniedException("Somente o técnico atribuído pode resolver o chamado");
        }

        // REGRA: técnico não pode resolver chamado de outro setor (defesa em profundidade)
        if (usuarioLogado.getSetor() == null
                || !usuarioLogado.getSetor().getId().equals(chamado.getCategoria().getSetor().getId())) {
            throw new AccessDeniedException("Você não pode resolver chamados de outro setor");
        }

        if (req.solucao() == null || req.solucao().isBlank()) {
            throw new RequisicaoInvalidaException("A solução é obrigatória");
        }
        chamado.setSolucao(req.solucao().trim());
        chamado.setDataFechamento(LocalDateTime.now());
        chamado.setStatus(Status.RESOLVIDO);
        return chamadoMapper.toDetalheResponse(chamadoRepository.save(chamado));
    }

    //regra 5: cancelar

    @Transactional
    public ChamadoDetalheResponseDto cancelar(Long id, CancelarRequestDto req) {
        ChamadoModel chamado = buscarModel(id);
        UsuarioModel usuarioLogado = authenticatedUserHelper.getAuthenticatedUser();

        // REGRA: apenas SOLICITANTE pode cancelar
        if (usuarioLogado.getTipo() != TipoUsuario.SOLICITANTE) {
            throw new AccessDeniedException("Apenas solicitantes podem cancelar chamados");
        }

        exigirStatus(chamado, Status.ABERTO, "cancelado");

        // REGRA DE DONO DO RECURSO: somente o solicitante do chamado pode cancelá-lo
        if (!chamado.getSolicitante().getId().equals(usuarioLogado.getId())) {
            throw new AccessDeniedException("Somente o solicitante do chamado pode cancelá-lo");
        }

        chamado.setStatus(Status.CANCELADO);
        return chamadoMapper.toDetalheResponse(chamadoRepository.save(chamado));
    }

    // regras 6 e 7: interações

    @Transactional
    public InteracaoResponseDto registrarInteracao(Long chamadoId, InteracaoRequestDto req) {
        ChamadoModel chamado = buscarModel(chamadoId);
        UsuarioModel usuarioLogado = authenticatedUserHelper.getAuthenticatedUser();

        if (chamado.getStatus() == Status.RESOLVIDO || chamado.getStatus() == Status.CANCELADO) {
            throw new RegraNegocioException(
                    "Chamado " + chamado.getStatus() + " não aceita novas interações");
        }

        // REGRA DE DONO DO RECURSO: apenas o solicitante ou o técnico atribuído podem interagir
        boolean ehSolicitante = chamado.getSolicitante().getId().equals(usuarioLogado.getId());
        boolean ehTecnico = chamado.getTecnico() != null
                && chamado.getTecnico().getId().equals(usuarioLogado.getId());

        if (!ehSolicitante && !ehTecnico) {
            throw new AccessDeniedException(
                    "Apenas o solicitante e o técnico atribuído podem registrar interações");
        }

        InteracaoModel interacao = new InteracaoModel();
        interacao.setTexto(req.texto().trim());
        interacao.setDataHora(LocalDateTime.now());
        interacao.setChamado(chamado);
        interacao.setAutor(usuarioLogado); // USA O USUÁRIO LOGADO
        return interacaoMapper.toResponse(interacaoRepository.save(interacao));
    }



    // Ciclo de vida: ABERTO -> EM_ATENDIMENTO -> RESOLVIDO e ABERTO -> CANCELADO.
    private void exigirStatus(ChamadoModel chamado, Status esperado, String acao) {
        if (chamado.getStatus() != esperado) {
            throw new RegraNegocioException("Chamado com status " + chamado.getStatus()
                    + " não pode ser " + acao + " (exige status " + esperado + ")");
        }
    }

    private ChamadoModel buscarModel(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado: " + id));
    }

    private UsuarioModel buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));
    }
}