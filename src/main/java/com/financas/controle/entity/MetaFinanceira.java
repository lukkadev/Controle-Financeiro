package com.financas.controle.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "metas_financeiras")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetaFinanceira {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(name = "valor_meta", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorMeta;

    @Column(name = "valor_atual", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorAtual;

    @Column(name = "data_inicial", nullable = false)
    private LocalDate dataInicial;

    @Column(name = "data_final", nullable = false)
    private LocalDate dataFinal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Transient
    public BigDecimal getProgressoPercentual() {
        if (valorMeta == null || valorMeta.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal percentual = valorAtual
                .multiply(BigDecimal.valueOf(100))
                .divide(valorMeta, 2, RoundingMode.HALF_UP);
        return percentual.min(BigDecimal.valueOf(100));
    }

    @Transient
    public boolean isConcluida() {
        return valorAtual.compareTo(valorMeta) >= 0;
    }
}
