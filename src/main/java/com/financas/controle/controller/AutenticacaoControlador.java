package com.financas.controle.controller;

import com.financas.controle.dto.requisicao.AutenticacaoRequisicao;
import com.financas.controle.dto.resposta.AutenticacaoResposta;
import com.financas.controle.service.AutenticacaoServico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/autenticacao")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Login e emissão de tokens JWT")
public class AutenticacaoControlador {

    private final AutenticacaoServico autenticacaoServico;

    @PostMapping("/login")
    @Operation(summary = "Realiza login e retorna um token JWT")
    public ResponseEntity<AutenticacaoResposta> login(
            @Valid @RequestBody AutenticacaoRequisicao requisicao) {
        return ResponseEntity.ok(autenticacaoServico.autenticar(requisicao));
    }
}
