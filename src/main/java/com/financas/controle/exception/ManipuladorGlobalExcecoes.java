package com.financas.controle.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class ManipuladorGlobalExcecoes {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<RespostaErro> tratarNaoEncontrado(RecursoNaoEncontradoException ex,
                                                            HttpServletRequest req) {
        log.warn("Recurso não encontrado: {}", ex.getMessage());
        RespostaErro corpo = RespostaErro.de(HttpStatus.NOT_FOUND.value(),
                "Não encontrado", ex.getMessage(), req.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(corpo);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<RespostaErro> tratarRegraNegocio(RegraNegocioException ex,
                                                           HttpServletRequest req) {
        log.warn("Regra de negócio violada: {}", ex.getMessage());
        RespostaErro corpo = RespostaErro.de(HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida", ex.getMessage(), req.getRequestURI());
        return ResponseEntity.badRequest().body(corpo);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespostaErro> tratarValidacao(MethodArgumentNotValidException ex,
                                                        HttpServletRequest req) {
        List<String> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatarErroCampo)
                .toList();
        RespostaErro corpo = RespostaErro.de(HttpStatus.BAD_REQUEST.value(),
                "Erro de validação", "Um ou mais campos são inválidos.",
                req.getRequestURI(), detalhes);
        return ResponseEntity.badRequest().body(corpo);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<RespostaErro> tratarCredenciaisInvalidas(BadCredentialsException ex,
                                                                   HttpServletRequest req) {
        RespostaErro corpo = RespostaErro.de(HttpStatus.UNAUTHORIZED.value(),
                "Não autorizado", "E-mail ou senha inválidos.", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(corpo);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<RespostaErro> tratarAcessoNegado(AccessDeniedException ex,
                                                           HttpServletRequest req) {
        RespostaErro corpo = RespostaErro.de(HttpStatus.FORBIDDEN.value(),
                "Acesso negado", "Você não tem permissão para acessar este recurso.",
                req.getRequestURI());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(corpo);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespostaErro> tratarErroInterno(Exception ex, HttpServletRequest req) {
        log.error("Erro interno não tratado", ex);
        RespostaErro corpo = RespostaErro.de(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro interno", "Ocorreu um erro inesperado. Tente novamente mais tarde.",
                req.getRequestURI());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(corpo);
    }

    private String formatarErroCampo(FieldError erro) {
        return erro.getField() + ": " + erro.getDefaultMessage();
    }
}
