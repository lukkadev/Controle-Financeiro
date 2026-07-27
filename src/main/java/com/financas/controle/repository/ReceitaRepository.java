package com.financas.controle.repository;

import com.financas.controle.entity.Receita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    List<Receita> findByUsuarioIdOrderByDataDesc(Long usuarioId);

    Optional<Receita> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<Receita> findByUsuarioIdAndDataBetweenOrderByDataDesc(Long usuarioId, LocalDate inicio, LocalDate fim);

    long countByUsuarioId(Long usuarioId);

    @Query("SELECT COALESCE(SUM(r.valor), 0) FROM Receita r WHERE r.usuario.id = :usuarioId")
    BigDecimal somarTotalPorUsuario(@Param("usuarioId") Long usuarioId);

    @Query("SELECT COALESCE(SUM(r.valor), 0) FROM Receita r " +
            "WHERE r.usuario.id = :usuarioId AND r.data BETWEEN :inicio AND :fim")
    BigDecimal somarPorUsuarioEPeriodo(@Param("usuarioId") Long usuarioId,
                                       @Param("inicio") LocalDate inicio,
                                       @Param("fim") LocalDate fim);

    @Query("SELECT c.nome, c.cor, COALESCE(SUM(r.valor), 0) FROM Receita r " +
            "JOIN r.categoria c WHERE r.usuario.id = :usuarioId " +
            "AND r.data BETWEEN :inicio AND :fim GROUP BY c.nome, c.cor ORDER BY SUM(r.valor) DESC")
    List<Object[]> agruparPorCategoria(@Param("usuarioId") Long usuarioId,
                                       @Param("inicio") LocalDate inicio,
                                       @Param("fim") LocalDate fim);
}
