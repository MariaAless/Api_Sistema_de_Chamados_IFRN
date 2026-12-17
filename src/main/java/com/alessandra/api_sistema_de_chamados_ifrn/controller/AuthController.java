package com.alessandra.api_sistema_de_chamados_ifrn.controller;

import com.alessandra.api_sistema_de_chamados_ifrn.dto.LoginRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.LoginResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.RegistroRequestDto;
import com.alessandra.api_sistema_de_chamados_ifrn.dto.UsuarioResponseDto;
import com.alessandra.api_sistema_de_chamados_ifrn.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<UsuarioResponseDto> registrar(@Valid @RequestBody RegistroRequestDto request) {
        UsuarioResponseDto usuario = authService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        LoginResponseDto resposta = authService.login(request);
        return ResponseEntity.ok(resposta);
    }
}
