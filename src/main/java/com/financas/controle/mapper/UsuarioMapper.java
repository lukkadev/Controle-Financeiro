package com.financas.controle.mapper;

import com.financas.controle.dto.resposta.UsuarioResposta;
import com.financas.controle.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResposta paraResposta(Usuario usuario) {
        return new UsuarioResposta(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getCriadoEm());
    }
}
