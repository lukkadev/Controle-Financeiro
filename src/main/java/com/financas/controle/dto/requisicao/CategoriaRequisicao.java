package com.financas.controle.dto.requisicao;

import com.financas.controle.entity.TipoCategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoriaRequisicao(

        @NotBlank(message = "O nome da categoria é obrigatório.")
        @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres.")
        String nome,

        @NotNull(message = "O tipo da categoria é obrigatório (RECEITA ou DESPESA).")
        TipoCategoria tipo,

        @NotBlank(message = "A cor é obrigatória.")
        @Pattern(regexp = "^#([A-Fa-f0-9]{6})$", message = "A cor deve estar no formato hexadecimal, ex.: #4E79A7.")
        String cor
) {
}
