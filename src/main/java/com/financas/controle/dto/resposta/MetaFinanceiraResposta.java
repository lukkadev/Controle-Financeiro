package com.financas.controle.dto.resposta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetaFinanceiraResposta(
        Long id,
        String descricao,
        BigDecimal valorMeta,
        BigDecimal valorAtual,
        BigDecimal progressoPercentual,
        boolean concluida,
        LocalDate dataInicial,
        LocalDate dataFinal
) {
}
