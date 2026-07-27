package com.financas.controle.dto.requisicao;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetaFinanceiraRequisicao(

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres.")
        String descricao,

        @NotNull(message = "O valor da meta é obrigatório.")
        @DecimalMin(value = "0.01", message = "O valor da meta deve ser maior que zero.")
        @Digits(integer = 13, fraction = 2, message = "O valor deve ter no máximo 2 casas decimais.")
        BigDecimal valorMeta,

        @NotNull(message = "O valor atual é obrigatório.")
        @PositiveOrZero(message = "O valor atual não pode ser negativo.")
        @Digits(integer = 13, fraction = 2, message = "O valor deve ter no máximo 2 casas decimais.")
        BigDecimal valorAtual,

        @NotNull(message = "A data inicial é obrigatória.")
        LocalDate dataInicial,

        @NotNull(message = "A data final é obrigatória.")
        LocalDate dataFinal
) {
}
