package com.financas.controle.service;

import com.financas.controle.dto.resposta.*;
import com.financas.controle.mapper.MetaFinanceiraMapper;
import com.financas.controle.mapper.MovimentacaoMapper;
import com.financas.controle.repository.DespesaRepository;
import com.financas.controle.repository.MetaFinanceiraRepository;
import com.financas.controle.repository.ReceitaRepository;
import com.financas.controle.security.UsuarioLogado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DashboardServico {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final int QTD_ULTIMAS_MOVIMENTACOES = 8;
    private static final int MESES_HISTORICO = 6;

    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final MetaFinanceiraRepository metaRepository;
    private final MovimentacaoMapper movimentacaoMapper;
    private final MetaFinanceiraMapper metaMapper;
    private final UsuarioLogado usuarioLogado;

    @Transactional(readOnly = true)
    public ResumoDashboardResposta resumo() {
        Long usuarioId = usuarioLogado.obterId();

        BigDecimal totalReceitas = receitaRepository.somarTotalPorUsuario(usuarioId);
        BigDecimal totalDespesas = despesaRepository.somarTotalPorUsuario(usuarioId);
        BigDecimal saldoAtual = totalReceitas.subtract(totalDespesas);

        YearMonth mesAtual = YearMonth.now();
        LocalDate inicio = mesAtual.atDay(1);
        LocalDate fim = mesAtual.atEndOfMonth();

        BigDecimal receitasMes = receitaRepository.somarPorUsuarioEPeriodo(usuarioId, inicio, fim);
        BigDecimal despesasMes = despesaRepository.somarPorUsuarioEPeriodo(usuarioId, inicio, fim);
        BigDecimal lucroMes = receitasMes.subtract(despesasMes);

        long quantidade = receitaRepository.countByUsuarioId(usuarioId)
                + despesaRepository.countByUsuarioId(usuarioId);

        List<MovimentacaoResposta> ultimas = obterUltimasMovimentacoes(usuarioId);

        List<MetaFinanceiraResposta> metas = metaRepository
                .findByUsuarioIdOrderByDataFinalAsc(usuarioId).stream()
                .map(metaMapper::paraResposta).toList();

        return new ResumoDashboardResposta(
                saldoAtual, totalReceitas, totalDespesas,
                receitasMes, despesasMes, lucroMes,
                quantidade, ultimas, metas);
    }

    private List<MovimentacaoResposta> obterUltimasMovimentacoes(Long usuarioId) {
        Stream<MovimentacaoResposta> receitas = receitaRepository
                .findByUsuarioIdOrderByDataDesc(usuarioId).stream()
                .map(movimentacaoMapper::paraResposta);
        Stream<MovimentacaoResposta> despesas = despesaRepository
                .findByUsuarioIdOrderByDataDesc(usuarioId).stream()
                .map(movimentacaoMapper::paraResposta);

        return Stream.concat(receitas, despesas)
                .sorted((a, b) -> b.data().compareTo(a.data()))
                .limit(QTD_ULTIMAS_MOVIMENTACOES)
                .toList();
    }

    @Transactional(readOnly = true)
    public GraficosResposta graficos() {
        Long usuarioId = usuarioLogado.obterId();

        YearMonth mesAtual = YearMonth.now();
        LocalDate inicioMes = mesAtual.atDay(1);
        LocalDate fimMes = mesAtual.atEndOfMonth();

        List<GraficosResposta.FatiaCategoria> despesasPorCategoria =
                converterFatias(despesaRepository.agruparPorCategoria(usuarioId, inicioMes, fimMes));
        List<GraficosResposta.FatiaCategoria> receitasPorCategoria =
                converterFatias(receitaRepository.agruparPorCategoria(usuarioId, inicioMes, fimMes));

        List<GraficosResposta.PontoMensal> evolucaoMensal = new ArrayList<>();
        List<GraficosResposta.PontoSaldo> evolucaoSaldo = new ArrayList<>();
        BigDecimal saldoAcumulado = BigDecimal.ZERO;

        for (int i = MESES_HISTORICO - 1; i >= 0; i--) {
            YearMonth mes = mesAtual.minusMonths(i);
            LocalDate ini = mes.atDay(1);
            LocalDate fim = mes.atEndOfMonth();

            BigDecimal receitas = receitaRepository.somarPorUsuarioEPeriodo(usuarioId, ini, fim);
            BigDecimal despesas = despesaRepository.somarPorUsuarioEPeriodo(usuarioId, ini, fim);
            saldoAcumulado = saldoAcumulado.add(receitas).subtract(despesas);

            String rotulo = rotuloMes(mes);
            evolucaoMensal.add(new GraficosResposta.PontoMensal(rotulo, receitas, despesas));
            evolucaoSaldo.add(new GraficosResposta.PontoSaldo(rotulo, saldoAcumulado));
        }

        return new GraficosResposta(
                despesasPorCategoria, receitasPorCategoria, evolucaoMensal, evolucaoSaldo);
    }

    @Transactional(readOnly = true)
    public RelatorioMensalResposta relatorioMensal(Integer ano, Integer mes) {
        Long usuarioId = usuarioLogado.obterId();

        YearMonth referencia = (ano != null && mes != null)
                ? YearMonth.of(ano, mes)
                : YearMonth.now();

        LocalDate inicio = referencia.atDay(1);
        LocalDate fim = referencia.atEndOfMonth();

        BigDecimal totalReceitas = receitaRepository.somarPorUsuarioEPeriodo(usuarioId, inicio, fim);
        BigDecimal totalDespesas = despesaRepository.somarPorUsuarioEPeriodo(usuarioId, inicio, fim);
        BigDecimal saldoFinal = totalReceitas.subtract(totalDespesas);

        List<GraficosResposta.FatiaCategoria> maioresDespesas =
                converterFatias(despesaRepository.agruparPorCategoria(usuarioId, inicio, fim));
        List<GraficosResposta.FatiaCategoria> maioresReceitas =
                converterFatias(receitaRepository.agruparPorCategoria(usuarioId, inicio, fim));

        YearMonth anterior = referencia.minusMonths(1);
        LocalDate iniAnt = anterior.atDay(1);
        LocalDate fimAnt = anterior.atEndOfMonth();
        BigDecimal receitasAnt = receitaRepository.somarPorUsuarioEPeriodo(usuarioId, iniAnt, fimAnt);
        BigDecimal despesasAnt = despesaRepository.somarPorUsuarioEPeriodo(usuarioId, iniAnt, fimAnt);
        BigDecimal saldoAnterior = receitasAnt.subtract(despesasAnt);
        BigDecimal variacao = saldoFinal.subtract(saldoAnterior);

        return new RelatorioMensalResposta(
                referencia.getYear(),
                referencia.getMonthValue(),
                rotuloMes(referencia),
                totalReceitas, totalDespesas, saldoFinal,
                maioresDespesas, maioresReceitas,
                saldoAnterior, variacao);
    }

    private List<GraficosResposta.FatiaCategoria> converterFatias(List<Object[]> linhas) {
        List<GraficosResposta.FatiaCategoria> fatias = new ArrayList<>();
        for (Object[] linha : linhas) {
            String nome = (String) linha[0];
            String cor = (String) linha[1];
            BigDecimal total = (BigDecimal) linha[2];
            fatias.add(new GraficosResposta.FatiaCategoria(nome, cor, total));
        }
        return fatias;
    }

    private String rotuloMes(YearMonth mes) {
        String nomeMes = mes.getMonth().getDisplayName(TextStyle.SHORT, PT_BR);
        nomeMes = nomeMes.substring(0, 1).toUpperCase(PT_BR) + nomeMes.substring(1);
        return nomeMes + "/" + mes.getYear();
    }
}
