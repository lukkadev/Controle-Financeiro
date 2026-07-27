package com.financas.controle.service;

import com.financas.controle.dto.requisicao.MovimentacaoRequisicao;
import com.financas.controle.dto.resposta.MovimentacaoResposta;
import com.financas.controle.entity.Categoria;
import com.financas.controle.entity.Despesa;
import com.financas.controle.entity.TipoCategoria;
import com.financas.controle.entity.Usuario;
import com.financas.controle.exception.RecursoNaoEncontradoException;
import com.financas.controle.exception.RegraNegocioException;
import com.financas.controle.mapper.MovimentacaoMapper;
import com.financas.controle.repository.CategoriaRepository;
import com.financas.controle.repository.DespesaRepository;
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
public class DespesaServico {

    private final DespesaRepository despesaRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimentacaoMapper movimentacaoMapper;
    private final UsuarioLogado usuarioLogado;

    @Transactional(readOnly = true)
    public List<MovimentacaoResposta> listar() {
        Long usuarioId = usuarioLogado.obterId();
        return despesaRepository.findByUsuarioIdOrderByDataDesc(usuarioId).stream()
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

        Despesa despesa = Despesa.builder()
                .descricao(requisicao.descricao())
                .valor(requisicao.valor())
                .data(requisicao.data())
                .categoria(categoria)
                .usuario(usuario)
                .build();

        despesa = despesaRepository.save(despesa);
        log.info("Despesa criada: id={}, valor={}", despesa.getId(), despesa.getValor());
        return movimentacaoMapper.paraResposta(despesa);
    }

    @Transactional
    public MovimentacaoResposta atualizar(Long id, MovimentacaoRequisicao requisicao) {
        Despesa despesa = buscarEntidade(id);
        Categoria categoria = validarCategoria(requisicao.categoriaId());

        despesa.setDescricao(requisicao.descricao());
        despesa.setValor(requisicao.valor());
        despesa.setData(requisicao.data());
        despesa.setCategoria(categoria);

        despesa = despesaRepository.save(despesa);
        log.info("Despesa atualizada: id={}", id);
        return movimentacaoMapper.paraResposta(despesa);
    }

    @Transactional
    public void excluir(Long id) {
        Despesa despesa = buscarEntidade(id);
        despesaRepository.delete(despesa);
        log.info("Despesa excluída: id={}", id);
    }

    private Despesa buscarEntidade(Long id) {
        return despesaRepository.findByIdAndUsuarioId(id, usuarioLogado.obterId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Despesa não encontrada: " + id));
    }

    private Categoria validarCategoria(Long categoriaId) {
        Categoria categoria = categoriaRepository
                .findByIdAndUsuarioId(categoriaId, usuarioLogado.obterId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada: " + categoriaId));
        if (categoria.getTipo() != TipoCategoria.DESPESA) {
            throw new RegraNegocioException(
                    "A categoria informada não é do tipo DESPESA.");
        }
        return categoria;
    }
}
