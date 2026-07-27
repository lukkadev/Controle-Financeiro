package com.financas.controle.mapper;

import com.financas.controle.dto.resposta.CategoriaResposta;
import com.financas.controle.entity.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public CategoriaResposta paraResposta(Categoria categoria) {
        return new CategoriaResposta(
                categoria.getId(),
                categoria.getNome(),
                categoria.getTipo(),
                categoria.getCor());
    }
}
