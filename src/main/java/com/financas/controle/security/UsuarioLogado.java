package com.financas.controle.security;

import com.financas.controle.exception.RegraNegocioException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioLogado {

    public UsuarioAutenticado obter() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao == null || !(autenticacao.getPrincipal() instanceof UsuarioAutenticado usuario)) {
            throw new RegraNegocioException("Nenhum usuário autenticado no contexto.");
        }
        return usuario;
    }

    public Long obterId() {
        return obter().getId();
    }
}
