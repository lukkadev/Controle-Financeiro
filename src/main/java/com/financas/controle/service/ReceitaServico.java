package com.financas.controle.service;

import com.financas.controle.dto.requisicao.MovimentacaoRequisicao;
import com.financas.controle.dto.resposta.MovimentacaoResposta;
import com.financas.controle.entity.Categoria;
import com.financas.controle.entity.Receita;
import com.financas.controle.entity.TipoCategoria;
import com.financas.controle.entity.Usuario;
import com.financas.controle.exception.RecursoNaoEncontradoException;
import com.financas.controle.exception.RegraNegocioException;
import com.financas.controle.mapper.MovimentacaoMapper;
import com.financas.controle.repository.CategoriaRepository;
import com.financas.controle.repository.ReceitaRepository;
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
public class ReceitaServico {

    private final ReceitaRepository receitaRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimentacaoMapper movimentacaoMapper;
    private final UsuarioLogado usuarioLogado;

    @Transactional(readOnly = true)
    public List<MovimentacaoResposta> listar() {
        Long usuarioId = usuarioLogado.obterId();
        return receitaRepository.findByUsuarioIdOrderByDataDesc(usuarioId).stream()
                .map(movimentacaoMapper::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public MovimentacaoResposta buscarPorId(Long id) {
        return movimentacaoMapper.paraResposta(buscarEntidade(id));
    }

    @Transactional
    public MovimentacaoResposta criar(MovimentacaoRequisicao requisicao) {
        Usuario usuario = usuarioRepository.getReferenceById(usuarioLogado.obterId());
        Categoria categoria = validarCategoria(requisicao.categoriaId());

        Receita receita = Receita.builder()
                .descricao(requisicao.descricao())
                .valor(requisicao.valor())
                .data(requisicao.data())
                .categoria(categoria)
                .usuario(usuario)
                .build();

        receita = receitaRepository.save(receita);
        log.info("Receita criada: id={}, valor={}", receita.getId(), receita.getValor());
        return movimentacaoMapper.paraResposta(receita);
    }

    @Transactional
    public MovimentacaoResposta atualizar(Long id, MovimentacaoRequisicao requisicao) {
        Receita receita = buscarEntidade(id);
        Categoria categoria = validarCategoria(requisicao.categoriaId());

        receita.setDescricao(requisicao.descricao());
        receita.setValor(requisicao.valor());
        receita.setData(requisicao.data());
        receita.setCategoria(categoria);

        receita = receitaRepository.save(receita);
        log.info("Receita atualizada: id={}", id);
        return movimentacaoMapper.paraResposta(receita);
    }

    @Transactional
    public void excluir(Long id) {
        Receita receita = buscarEntidade(id);
        receitaRepository.delete(receita);
        log.info("Receita excluída: id={}", id);
    }

    private Receita buscarEntidade(Long id) {
        return receitaRepository.findByIdAndUsuarioId(id, usuarioLogado.obterId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Receita não encontrada: " + id));
    }

    private Categoria validarCategoria(Long categoriaId) {
        Categoria categoria = categoriaRepository
                .findByIdAndUsuarioId(categoriaId, usuarioLogado.obterId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada: " + categoriaId));
        if (categoria.getTipo() != TipoCategoria.RECEITA) {
            throw new RegraNegocioException(
                    "A categoria informada não é do tipo RECEITA.");
        }
        return categoria;
    }
}
