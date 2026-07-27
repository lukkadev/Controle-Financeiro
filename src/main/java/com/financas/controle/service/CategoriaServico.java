package com.financas.controle.service;

import com.financas.controle.dto.requisicao.CategoriaRequisicao;
import com.financas.controle.dto.resposta.CategoriaResposta;
import com.financas.controle.entity.Categoria;
import com.financas.controle.entity.TipoCategoria;
import com.financas.controle.entity.Usuario;
import com.financas.controle.exception.RecursoNaoEncontradoException;
import com.financas.controle.mapper.CategoriaMapper;
import com.financas.controle.repository.CategoriaRepository;
import com.financas.controle.repository.UsuarioRepository;
import com.financas.controle.security.UsuarioLogado;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoriaServico {

    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaMapper categoriaMapper;
    private final UsuarioLogado usuarioLogado;

    @Transactional(readOnly = true)
    public List<CategoriaResposta> listar(TipoCategoria tipo) {
        Long usuarioId = usuarioLogado.obterId();
        List<Categoria> categorias = (tipo == null)
                ? categoriaRepository.findByUsuarioId(usuarioId)
                : categoriaRepository.findByUsuarioIdAndTipo(usuarioId, tipo);
        return categorias.stream().map(categoriaMapper::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResposta buscarPorId(Long id) {
        return categoriaMapper.paraResposta(buscarEntidade(id));
    }

    @Transactional
    public CategoriaResposta criar(CategoriaRequisicao requisicao) {
        Usuario usuario = referenciaUsuario();
        Categoria categoria = Categoria.builder()
                .nome(requisicao.nome())
                .tipo(requisicao.tipo())
                .cor(requisicao.cor())
                .usuario(usuario)
                .build();
        categoria = categoriaRepository.save(categoria);
        log.info("Categoria criada: id={}, usuario={}", categoria.getId(), usuario.getId());
        return categoriaMapper.paraResposta(categoria);
    }

    @Transactional
    public CategoriaResposta atualizar(Long id, CategoriaRequisicao requisicao) {
        Categoria categoria = buscarEntidade(id);
        categoria.setNome(requisicao.nome());
        categoria.setTipo(requisicao.tipo());
        categoria.setCor(requisicao.cor());
        categoria = categoriaRepository.save(categoria);
        log.info("Categoria atualizada: id={}", id);
        return categoriaMapper.paraResposta(categoria);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarEntidade(id);
        categoriaRepository.delete(categoria);
        log.info("Categoria excluída: id={}", id);
    }

    private Categoria buscarEntidade(Long id) {
        Long usuarioId = usuarioLogado.obterId();
        return categoriaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada: " + id));
    }

    private Usuario referenciaUsuario() {
        return usuarioRepository.getReferenceById(usuarioLogado.obterId());
    }
}
