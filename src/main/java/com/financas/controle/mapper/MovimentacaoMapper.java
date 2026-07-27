package com.financas.controle.mapper;

import com.financas.controle.dto.resposta.MovimentacaoResposta;
import com.financas.controle.entity.Despesa;
import com.financas.controle.entity.Receita;
import org.springframework.stereotype.Component;

@Component
public class MovimentacaoMapper {

    public MovimentacaoResposta paraResposta(Receita receita) {
        return new MovimentacaoResposta(
                receita.getId(),
                receita.getDescricao(),
                receita.getValor(),
                receita.getData(),
                receita.getCategoria().getId(),
                receita.getCategoria().getNome(),
                receita.getCategoria().getCor());
    }

    public MovimentacaoResposta paraResposta(Despesa despesa) {
        return new MovimentacaoResposta(
                despesa.getId(),
                despesa.getDescricao(),
                despesa.getValor(),
                despesa.getData(),
                despesa.getCategoria().getId(),
                despesa.getCategoria().getNome(),
                despesa.getCategoria().getCor());
    }
}
