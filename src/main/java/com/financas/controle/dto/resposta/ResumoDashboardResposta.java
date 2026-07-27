package com.financas.controle.dto.resposta;

import java.math.BigDecimal;
import java.util.List;

public record ResumoDashboardResposta(
        BigDecimal saldoAtual,
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal totalReceitasMes,
        BigDecimal totalDespesasMes,
        BigDecimal lucroMes,
        long quantidadeMovimentacoes,
        List<MovimentacaoResposta> ultimasMovimentacoes,
        List<MetaFinanceiraResposta> metas
) {
}
