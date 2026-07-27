package com.financas.controle.dto.resposta;

public record AutenticacaoResposta(
        String token,
        String tipo,
        Long usuarioId,
        String nome,
        String email
) {
    public static AutenticacaoResposta de(String token, Long usuarioId, String nome, String email) {
        return new AutenticacaoResposta(token, "Bearer", usuarioId, nome, email);
    }
}
