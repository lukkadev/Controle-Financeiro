package com.financas.controle.repository;

import com.financas.controle.entity.MetaFinanceira;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MetaFinanceiraRepository extends JpaRepository<MetaFinanceira, Long> {

    List<MetaFinanceira> findByUsuarioIdOrderByDataFinalAsc(Long usuarioId);

    Optional<MetaFinanceira> findByIdAndUsuarioId(Long id, Long usuarioId);
}
