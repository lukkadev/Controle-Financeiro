package com.financas.controle.mapper;

import com.financas.controle.dto.resposta.MetaFinanceiraResposta;
import com.financas.controle.entity.MetaFinanceira;
import org.springframework.stereotype.Component;

@Component
public class MetaFinanceiraMapper {

    public MetaFinanceiraResposta paraResposta(MetaFinanceira meta) {
        return new MetaFinanceiraResposta(
                meta.getId(),
                meta.getDescricao(),
                meta.getValorMeta(),
                meta.getValorAtual(),
                meta.getProgressoPercentual(),
                meta.isConcluida(),
                meta.getDataInicial(),
                meta.getDataFinal());
    }
}
