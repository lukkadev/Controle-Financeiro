package com.financas.controle.repository;

import com.financas.controle.entity.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    List<Despesa> findByUsuarioIdOrderByDataDesc(Long usuarioId);

    Optional<Despesa> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<Despesa> findByUsuarioIdAndDataBetweenOrderByDataDesc(Long usuarioId, LocalDate inicio, LocalDate fim);

    long countByUsuarioId(Long usuarioId);

    @Query("SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d WHERE d.usuario.id = :usuarioId")
    BigDecimal somarTotalPorUsuario(@Param("usuarioId") Long usuarioId);

    @Query("SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d " +
            "WHERE d.usuario.id = :usuarioId AND d.data BETWEEN :inicio AND :fim")
    BigDecimal somarPorUsuarioEPeriodo(@Param("usuarioId") Long usuarioId,
                                       @Param("inicio") LocalDate inicio,
                                       @Param("fim") LocalDate fim);

    @Query("SELECT c.nome, c.cor, COALESCE(SUM(d.valor), 0) FROM Despesa d " +
            "JOIN d.categoria c WHERE d.usuario.id = :usuarioId " +
            "AND d.data BETWEEN :inicio AND :fim GROUP BY c.nome, c.cor ORDER BY SUM(d.valor) DESC")
    List<Object[]> agruparPorCategoria(@Param("usuarioId") Long usuarioId,
                                       @Param("inicio") LocalDate inicio,
                                       @Param("fim") LocalDate fim);
}
