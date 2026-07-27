package com.financas.controle.controller;

import com.financas.controle.dto.requisicao.CategoriaRequisicao;
import com.financas.controle.dto.resposta.CategoriaResposta;
import com.financas.controle.entity.TipoCategoria;
import com.financas.controle.service.CategoriaServico;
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
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "Gerenciamento de categorias de receitas e despesas")
public class CategoriaControlador {

    private final CategoriaServico categoriaServico;

    @GetMapping
    @Operation(summary = "Lista as categorias do usuário, opcionalmente filtrando por tipo")
    public ResponseEntity<List<CategoriaResposta>> listar(
            @RequestParam(required = false) TipoCategoria tipo) {
        return ResponseEntity.ok(categoriaServico.listar(tipo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma categoria por id")
    public ResponseEntity<CategoriaResposta> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaServico.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova categoria")
    public ResponseEntity<CategoriaResposta> criar(
            @Valid @RequestBody CategoriaRequisicao requisicao) {
        CategoriaResposta criada = categoriaServico.criar(requisicao);
        return ResponseEntity
                .created(URI.create("/api/categorias/" + criada.id()))
                .body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma categoria existente")
    public ResponseEntity<CategoriaResposta> atualizar(
            @PathVariable Long id, @Valid @RequestBody CategoriaRequisicao requisicao) {
        return ResponseEntity.ok(categoriaServico.atualizar(id, requisicao));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma categoria")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        categoriaServico.excluir(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
