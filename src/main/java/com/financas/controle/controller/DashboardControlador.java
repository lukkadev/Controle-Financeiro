package com.financas.controle.controller;

import com.financas.controle.dto.resposta.GraficosResposta;
import com.financas.controle.dto.resposta.RelatorioMensalResposta;
import com.financas.controle.dto.resposta.ResumoDashboardResposta;
import com.financas.controle.service.DashboardServico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Resumos, gráficos e relatórios financeiros")
public class DashboardControlador {

    private final DashboardServico dashboardServico;

    @GetMapping("/resumo")
    @Operation(summary = "Retorna saldo, totais, lucro do mês, últimas movimentações e metas")
    public ResponseEntity<ResumoDashboardResposta> resumo() {
        return ResponseEntity.ok(dashboardServico.resumo());
    }

    @GetMapping("/graficos")
    @Operation(summary = "Retorna os dados dos gráficos (pizza, barras e linha)")
    public ResponseEntity<GraficosResposta> graficos() {
        return ResponseEntity.ok(dashboardServico.graficos());
    }

    @GetMapping("/relatorio-mensal")
    @Operation(summary = "Retorna o relatório financeiro de um mês (padrão: mês atual)")
    public ResponseEntity<RelatorioMensalResposta> relatorioMensal(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes) {
        return ResponseEntity.ok(dashboardServico.relatorioMensal(ano, mes));
    }
}
