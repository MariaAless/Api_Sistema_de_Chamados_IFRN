package com.alessandra.api_sistema_de_chamados_ifrn.security;

import com.alessandra.api_sistema_de_chamados_ifrn.models.UsuarioModel;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedUserHelper {

    public UsuarioModel getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("Usuário não autenticado no contexto de segurança");
        }


        return (UsuarioModel) authentication.getPrincipal();
    }
}
