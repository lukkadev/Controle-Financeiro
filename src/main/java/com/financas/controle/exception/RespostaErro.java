package com.financas.controle.exception;

import java.time.LocalDateTime;
import java.util.List;

public record RespostaErro(
        LocalDateTime dataHora,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<String> detalhes
) {
    public static RespostaErro de(int status, String erro, String mensagem, String caminho) {
        return new RespostaErro(LocalDateTime.now(), status, erro, mensagem, caminho, List.of());
    }

    public static RespostaErro de(int status, String erro, String mensagem, String caminho, List<String> detalhes) {
        return new RespostaErro(LocalDateTime.now(), status, erro, mensagem, caminho, detalhes);
    }
}
