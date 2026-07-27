package com.financas.controle.service;

import com.financas.controle.dto.requisicao.UsuarioAtualizacaoRequisicao;
import com.financas.controle.dto.resposta.UsuarioResposta;
import com.financas.controle.entity.Usuario;
import com.financas.controle.exception.RecursoNaoEncontradoException;
import com.financas.controle.exception.RegraNegocioException;
import com.financas.controle.mapper.UsuarioMapper;
import com.financas.controle.repository.UsuarioRepository;
import com.financas.controle.security.UsuarioLogado;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioServico {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder codificadorSenha;
    private final UsuarioLogado usuarioLogado;

    @Transactional(readOnly = true)
    public UsuarioResposta obterPerfil() {
        return usuarioMapper.paraResposta(buscarUsuarioAutenticado());
    }

    @Transactional
    public UsuarioResposta atualizar(UsuarioAtualizacaoRequisicao requisicao) {
        Usuario usuario = buscarUsuarioAutenticado();

        if (!usuario.getEmail().equals(requisicao.email())
                && usuarioRepository.existsByEmail(requisicao.email())) {
            throw new RegraNegocioException("Já existe um usuário com este e-mail.");
        }

        usuario.setNome(requisicao.nome());
        usuario.setEmail(requisicao.email());

        if (StringUtils.hasText(requisicao.novaSenha())) {
            usuario.setSenha(codificadorSenha.encode(requisicao.novaSenha()));
        }

        usuario = usuarioRepository.save(usuario);
        log.info("Perfil atualizado: id={}", usuario.getId());
        return usuarioMapper.paraResposta(usuario);
    }

    @Transactional
    public void excluir() {
        Usuario usuario = buscarUsuarioAutenticado();
        usuarioRepository.delete(usuario);
        log.info("Usuário excluído: id={}", usuario.getId());
    }

    private Usuario buscarUsuarioAutenticado() {
        Long id = usuarioLogado.obterId();
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }
}
