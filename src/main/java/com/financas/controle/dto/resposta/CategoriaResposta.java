package com.financas.controle.dto.resposta;

import com.financas.controle.entity.TipoCategoria;

public record CategoriaResposta(
        Long id,
        String nome,
        TipoCategoria tipo,
        String cor
) {
}
