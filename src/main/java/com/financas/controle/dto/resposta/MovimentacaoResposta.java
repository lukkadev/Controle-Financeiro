package com.financas.controle.dto.resposta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentacaoResposta(
        Long id,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        Long categoriaId,
        String categoriaNome,
        String categoriaCor
) {
}
