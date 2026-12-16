package com.alessandra.api_sistema_de_chamados_ifrn.service;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.LoginRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.LoginResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.RegistroRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.UsuarioResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.enums.TipoUsuario;
import com.alessandra.api_sistema_de_chamados_ifrn.exception.RegraNegocioException;
import com.alessandra.api_sistema_de_chamados_ifrn.mapper.UsuarioMapper;
import com.alessandra.api_sistema_de_chamados_ifrn.models.UsuarioModel;
import com.alessandra.api_sistema_de_chamados_ifrn.repository.UsuarioRepository;
import com.alessandra.api_sistema_de_chamados_ifrn.security.JwtTokenProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UsuarioMapper usuarioMapper;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            UsuarioMapper usuarioMapper
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.usuarioMapper = usuarioMapper;
    }

    @Transactional
    public UsuarioResponseDto registrar(RegistroRequestDto req) {
        String email = req.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException("Já existe um usuário com o e-mail " + email);
        }

        UsuarioModel usuario = new UsuarioModel();
        usuario.setNome(req.nome().trim());
        usuario.setEmail(email);
        usuario.setMatricula(req.matricula().trim());
        usuario.setSenha(passwordEncoder.encode(req.senha())); // Hash BCrypt
        usuario.setTipo(TipoUsuario.SOLICITANTE);               // Sempre SOLICITANTE
        usuario.setSetor(null);

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }
    public LoginResponseDto login(LoginRequestDto req) {
        String email = req.email().trim().toLowerCase();

        UsuarioModel usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));

        if (!passwordEncoder.matches(req.senha(), usuario.getSenha())) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        String token = jwtTokenProvider.generateToken(usuario);

        return new LoginResponseDto(
                token,
                usuario.getTipo().name(),
                usuario.getNome(),
                usuario.getEmail()
        );
    }

}
