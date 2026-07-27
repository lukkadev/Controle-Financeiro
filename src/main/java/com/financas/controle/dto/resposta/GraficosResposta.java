package com.financas.controle.dto.resposta;

import java.math.BigDecimal;
import java.util.List;

public record GraficosResposta(
        List<FatiaCategoria> despesasPorCategoria,
        List<FatiaCategoria> receitasPorCategoria,
        List<PontoMensal> evolucaoMensal,
        List<PontoSaldo> evolucaoSaldo
) {

    public record FatiaCategoria(String categoria, String cor, BigDecimal total) {
    }

    public record PontoMensal(String mes, BigDecimal receitas, BigDecimal despesas) {
    }

    public record PontoSaldo(String mes, BigDecimal saldoAcumulado) {
    }
}
