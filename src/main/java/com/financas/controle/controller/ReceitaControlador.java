package com.financas.controle.controller;

import com.financas.controle.dto.requisicao.MovimentacaoRequisicao;
import com.financas.controle.dto.resposta.MovimentacaoResposta;
import com.financas.controle.service.ReceitaServico;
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
@RequestMapping("/api/receitas")
@RequiredArgsConstructor
@Tag(name = "Receitas", description = "Gerenciamento das entradas financeiras")
public class ReceitaControlador {

    private final ReceitaServico receitaServico;

    @GetMapping
    @Operation(summary = "Lista todas as receitas do usuário")
    public ResponseEntity<List<MovimentacaoResposta>> listar() {
        return ResponseEntity.ok(receitaServico.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma receita por id")
    public ResponseEntity<MovimentacaoResposta> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(receitaServico.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova receita")
    public ResponseEntity<MovimentacaoResposta> criar(
            @Valid @RequestBody MovimentacaoRequisicao requisicao) {
        MovimentacaoResposta criada = receitaServico.criar(requisicao);
        return ResponseEntity
                .created(URI.create("/api/receitas/" + criada.id()))
                .body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma receita existente")
    public ResponseEntity<MovimentacaoResposta> atualizar(
            @PathVariable Long id, @Valid @RequestBody MovimentacaoRequisicao requisicao) {
        return ResponseEntity.ok(receitaServico.atualizar(id, requisicao));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma receita")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        receitaServico.excluir(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
