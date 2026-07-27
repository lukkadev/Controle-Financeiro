package com.financas.controle.service;

import com.financas.controle.dto.requisicao.AutenticacaoRequisicao;
import com.financas.controle.dto.requisicao.RegistroRequisicao;
import com.financas.controle.dto.resposta.AutenticacaoResposta;
import com.financas.controle.entity.Usuario;
import com.financas.controle.exception.RegraNegocioException;
import com.financas.controle.repository.UsuarioRepository;
import com.financas.controle.security.JwtServico;
import com.financas.controle.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutenticacaoServico {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificadorSenha;
    private final AuthenticationManager gerenciadorAutenticacao;
    private final JwtServico jwtServico;

    @Transactional
    public AutenticacaoResposta registrar(RegistroRequisicao requisicao) {
        if (usuarioRepository.existsByEmail(requisicao.email())) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
        }

        Usuario usuario = Usuario.builder()
                .nome(requisicao.nome())
                .email(requisicao.email())
                .senha(codificadorSenha.encode(requisicao.senha()))
                .build();

        usuario = usuarioRepository.save(usuario);
        log.info("Novo usuário registrado: id={}, email={}", usuario.getId(), usuario.getEmail());

        String token = jwtServico.gerarToken(usuario.getEmail(), usuario.getId());
        return AutenticacaoResposta.de(token, usuario.getId(), usuario.getNome(), usuario.getEmail());
    }

    public AutenticacaoResposta autenticar(AutenticacaoRequisicao requisicao) {
        Authentication autenticacao = gerenciadorAutenticacao.authenticate(
                new UsernamePasswordAuthenticationToken(requisicao.email(), requisicao.senha()));

        UsuarioAutenticado usuario = (UsuarioAutenticado) autenticacao.getPrincipal();
        String token = jwtServico.gerarToken(usuario.getEmail(), usuario.getId());
        log.info("Usuário autenticado: id={}", usuario.getId());

        return AutenticacaoResposta.de(token, usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
