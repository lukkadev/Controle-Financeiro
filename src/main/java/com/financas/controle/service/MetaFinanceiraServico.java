package com.financas.controle.service;

import com.financas.controle.dto.requisicao.MetaFinanceiraRequisicao;
import com.financas.controle.dto.resposta.MetaFinanceiraResposta;
import com.financas.controle.entity.MetaFinanceira;
import com.financas.controle.entity.Usuario;
import com.financas.controle.exception.RecursoNaoEncontradoException;
import com.financas.controle.exception.RegraNegocioException;
import com.financas.controle.mapper.MetaFinanceiraMapper;
import com.financas.controle.repository.MetaFinanceiraRepository;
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
public class MetaFinanceiraServico {

    private final MetaFinanceiraRepository metaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MetaFinanceiraMapper metaMapper;
    private final UsuarioLogado usuarioLogado;

    @Transactional(readOnly = true)
    public List<MetaFinanceiraResposta> listar() {
        Long usuarioId = usuarioLogado.obterId();
        return metaRepository.findByUsuarioIdOrderByDataFinalAsc(usuarioId).stream()
                .map(metaMapper::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public MetaFinanceiraResposta buscarPorId(Long id) {
        return metaMapper.paraResposta(buscarEntidade(id));
    }

    @Transactional
    public MetaFinanceiraResposta criar(MetaFinanceiraRequisicao requisicao) {
        validarDatas(requisicao);
        validarValorAtual(requisicao);

        Usuario usuario = usuarioRepository.getReferenceById(usuarioLogado.obterId());
        MetaFinanceira meta = MetaFinanceira.builder()
                .descricao(requisicao.descricao())
                .valorMeta(requisicao.valorMeta())
                .valorAtual(requisicao.valorAtual())
                .dataInicial(requisicao.dataInicial())
                .dataFinal(requisicao.dataFinal())
                .usuario(usuario)
                .build();

        meta = metaRepository.save(meta);
        log.info("Meta criada: id={}", meta.getId());
        return metaMapper.paraResposta(meta);
    }

    @Transactional
    public MetaFinanceiraResposta atualizar(Long id, MetaFinanceiraRequisicao requisicao) {
        validarDatas(requisicao);
        validarValorAtual(requisicao);

        MetaFinanceira meta = buscarEntidade(id);
        meta.setDescricao(requisicao.descricao());
        meta.setValorMeta(requisicao.valorMeta());
        meta.setValorAtual(requisicao.valorAtual());
        meta.setDataInicial(requisicao.dataInicial());
        meta.setDataFinal(requisicao.dataFinal());

        meta = metaRepository.save(meta);
        log.info("Meta atualizada: id={}", id);
        return metaMapper.paraResposta(meta);
    }

    @Transactional
    public void excluir(Long id) {
        MetaFinanceira meta = buscarEntidade(id);
        metaRepository.delete(meta);
        log.info("Meta excluída: id={}", id);
    }

    private MetaFinanceira buscarEntidade(Long id) {
        return metaRepository.findByIdAndUsuarioId(id, usuarioLogado.obterId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Meta não encontrada: " + id));
    }

    private void validarDatas(MetaFinanceiraRequisicao requisicao) {
        if (requisicao.dataFinal().isBefore(requisicao.dataInicial())) {
            throw new RegraNegocioException(
                    "A data final não pode ser anterior à data inicial.");
        }
    }

    private void validarValorAtual(MetaFinanceiraRequisicao requisicao) {
        if (requisicao.valorAtual().compareTo(requisicao.valorMeta()) > 0) {
            throw new RegraNegocioException(
                    "O valor atual não pode ser maior que o valor da meta.");
        }
    }
}
