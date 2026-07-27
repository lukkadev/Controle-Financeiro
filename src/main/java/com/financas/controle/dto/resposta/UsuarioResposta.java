package com.financas.controle.dto.resposta;

import java.time.LocalDateTime;

public record UsuarioResposta(
        Long id,
        String nome,
        String email,
        LocalDateTime criadoEm
) {
}
