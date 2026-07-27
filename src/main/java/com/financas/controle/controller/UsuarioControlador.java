package com.financas.controle.controller;

import com.financas.controle.dto.requisicao.RegistroRequisicao;
import com.financas.controle.dto.requisicao.UsuarioAtualizacaoRequisicao;
import com.financas.controle.dto.resposta.AutenticacaoResposta;
import com.financas.controle.dto.resposta.UsuarioResposta;
import com.financas.controle.service.AutenticacaoServico;
import com.financas.controle.service.UsuarioServico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Cadastro e gerenciamento do perfil do usuário")
public class UsuarioControlador {

    private final UsuarioServico usuarioServico;
    private final AutenticacaoServico autenticacaoServico;

    @PostMapping
    @Operation(summary = "Registra um novo usuário (endpoint público) e retorna o token")
    public ResponseEntity<AutenticacaoResposta> registrar(
            @Valid @RequestBody RegistroRequisicao requisicao) {
        AutenticacaoResposta resposta = autenticacaoServico.registrar(requisicao);
        return ResponseEntity
                .created(URI.create("/api/usuarios/" + resposta.usuarioId()))
                .body(resposta);
    }

    @GetMapping("/perfil")
    @Operation(summary = "Retorna os dados do usuário autenticado")
    public ResponseEntity<UsuarioResposta> perfil() {
        return ResponseEntity.ok(usuarioServico.obterPerfil());
    }

    @PutMapping("/perfil")
    @Operation(summary = "Atualiza os dados do usuário autenticado")
    public ResponseEntity<UsuarioResposta> atualizar(
            @Valid @RequestBody UsuarioAtualizacaoRequisicao requisicao) {
        return ResponseEntity.ok(usuarioServico.atualizar(requisicao));
    }

    @DeleteMapping("/perfil")
    @Operation(summary = "Exclui a conta do usuário autenticado")
    public ResponseEntity<Void> excluir() {
        usuarioServico.excluir();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
