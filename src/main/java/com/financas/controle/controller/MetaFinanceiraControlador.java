package com.financas.controle.controller;

import com.financas.controle.dto.requisicao.MetaFinanceiraRequisicao;
import com.financas.controle.dto.resposta.MetaFinanceiraResposta;
import com.financas.controle.service.MetaFinanceiraServico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/metas")
@RequiredArgsConstructor
@Tag(name = "Metas", description = "Gerenciamento de metas financeiras")
public class MetaFinanceiraControlador {

    private final MetaFinanceiraServico metaServico;

    @GetMapping
    @Operation(summary = "Lista todas as metas do usuário com progresso calculado")
    public ResponseEntity<List<MetaFinanceiraResposta>> listar() {
        return ResponseEntity.ok(metaServico.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma meta por id")
    public ResponseEntity<MetaFinanceiraResposta> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(metaServico.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova meta financeira")
    public ResponseEntity<MetaFinanceiraResposta> criar(
            @Valid @RequestBody MetaFinanceiraRequisicao requisicao) {
        MetaFinanceiraResposta criada = metaServico.criar(requisicao);
        return ResponseEntity
                .created(URI.create("/api/metas/" + criada.id()))
                .body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma meta existente")
    public ResponseEntity<MetaFinanceiraResposta> atualizar(
            @PathVariable Long id, @Valid @RequestBody MetaFinanceiraRequisicao requisicao) {
        return ResponseEntity.ok(metaServico.atualizar(id, requisicao));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma meta")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        metaServico.excluir(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
