package com.financas.controle.controller;

import com.financas.controle.dto.requisicao.MovimentacaoRequisicao;
import com.financas.controle.dto.resposta.MovimentacaoResposta;
import com.financas.controle.service.DespesaServico;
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
@RequestMapping("/api/despesas")
@RequiredArgsConstructor
@Tag(name = "Despesas", description = "Gerenciamento das saídas financeiras")
public class DespesaControlador {

    private final DespesaServico despesaServico;

    @GetMapping
    @Operation(summary = "Lista todas as despesas do usuário")
    public ResponseEntity<List<MovimentacaoResposta>> listar() {
        return ResponseEntity.ok(despesaServico.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma despesa por id")
    public ResponseEntity<MovimentacaoResposta> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(despesaServico.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova despesa")
    public ResponseEntity<MovimentacaoResposta> criar(
            @Valid @RequestBody MovimentacaoRequisicao requisicao) {
        MovimentacaoResposta criada = despesaServico.criar(requisicao);
        return ResponseEntity
                .created(URI.create("/api/despesas/" + criada.id()))
                .body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma despesa existente")
    public ResponseEntity<MovimentacaoResposta> atualizar(
            @PathVariable Long id, @Valid @RequestBody MovimentacaoRequisicao requisicao) {
        return ResponseEntity.ok(despesaServico.atualizar(id, requisicao));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma despesa")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        despesaServico.excluir(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
