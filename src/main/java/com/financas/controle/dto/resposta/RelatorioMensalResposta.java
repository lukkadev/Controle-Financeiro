package com.financas.controle.dto.resposta;

import java.math.BigDecimal;
import java.util.List;

public record RelatorioMensalResposta(
        int ano,
        int mes,
        String mesReferencia,
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldoFinal,
        List<GraficosResposta.FatiaCategoria> maioresDespesas,
        List<GraficosResposta.FatiaCategoria> maioresReceitas,
        BigDecimal saldoMesAnterior,
        BigDecimal variacaoEmRelacaoMesAnterior
) {
}
