const graficos = {};
let cacheCategorias = [];

document.addEventListener('DOMContentLoaded', () => {
    if (!Api.estaAutenticado()) {
        window.location.href = 'login.html';
        return;
    }
    inicializarUsuario();
    configurarNavegacao();
    configurarFormularios();
    prepararFiltroRelatorio();
    carregarDashboard();
});

function inicializarUsuario() {
    const usuario = Api.obterUsuario();
    if (usuario) {
        document.getElementById('nomeUsuario').textContent = usuario.nome;
        document.getElementById('avatarUsuario').textContent =
            (usuario.nome || 'U').charAt(0).toUpperCase();
    }
    document.getElementById('botaoSair').addEventListener('click', () => {
        Api.encerrarSessao();
        window.location.href = 'login.html';
    });
    document.getElementById('botaoMenu').addEventListener('click', () => {
        document.getElementById('barraLateral').classList.toggle('aberta');
    });
}

const TITULOS = {
    dashboard: ['Dashboard', 'Visão geral das suas finanças'],
    receitas: ['Receitas', 'Gerencie suas entradas'],
    despesas: ['Despesas', 'Gerencie suas saídas'],
    categorias: ['Categorias', 'Organize suas movimentações'],
    metas: ['Metas', 'Acompanhe seus objetivos financeiros'],
    relatorio: ['Relatório mensal', 'Analise um período específico']
};

function configurarNavegacao() {
    document.querySelectorAll('.item-menu').forEach(item => {
        item.addEventListener('click', (evento) => {
            evento.preventDefault();
            const secao = item.dataset.secao;

            document.querySelectorAll('.item-menu').forEach(i => i.classList.remove('ativo'));
            item.classList.add('ativo');

            document.querySelectorAll('.secao').forEach(s => s.classList.remove('ativa'));
            document.getElementById('secao-' + secao).classList.add('ativa');

            const [titulo, subtitulo] = TITULOS[secao];
            document.getElementById('tituloSecao').textContent = titulo;
            document.getElementById('subtituloSecao').textContent = subtitulo;
            document.getElementById('barraLateral').classList.remove('aberta');

            if (secao === 'receitas') carregarReceitas();
            if (secao === 'despesas') carregarDespesas();
            if (secao === 'categorias') carregarCategorias();
            if (secao === 'metas') carregarMetas();
        });
    });
}

async function carregarDashboard() {
    try {
        const [resumo, dadosGraficos] = await Promise.all([Api.resumo(), Api.graficos()]);
        preencherIndicadores(resumo);
        preencherUltimas(resumo.ultimasMovimentacoes);
        preencherMetasResumo(resumo.metas);
        renderizarGraficos(dadosGraficos);
    } catch (erro) {
        notificar(erro.message, 'erro');
    }
}

function preencherIndicadores(r) {
    document.getElementById('indicadorSaldo').textContent = formatarMoeda(r.saldoAtual);
    document.getElementById('indicadorReceitas').textContent = formatarMoeda(r.totalReceitas);
    document.getElementById('indicadorDespesas').textContent = formatarMoeda(r.totalDespesas);
    document.getElementById('indicadorLucro').textContent = formatarMoeda(r.lucroMes);
    document.getElementById('indicadorReceitasMes').textContent = 'Mês: ' + formatarMoeda(r.totalReceitasMes);
    document.getElementById('indicadorDespesasMes').textContent = 'Mês: ' + formatarMoeda(r.totalDespesasMes);
    document.getElementById('indicadorMovimentacoes').textContent = r.quantidadeMovimentacoes + ' movimentações';
}

function preencherUltimas(movimentacoes) {
    const container = document.getElementById('listaUltimas');
    if (!movimentacoes || movimentacoes.length === 0) {
        container.innerHTML = '<div class="vazio">Nenhuma movimentação ainda.</div>';
        return;
    }
    container.innerHTML = movimentacoes.map(m => `
        <div class="linha-movimentacao">
            <span class="ponto-categoria" style="background:${m.categoriaCor}"></span>
            <div>
                <div class="mov-descricao">${escapar(m.descricao)}</div>
                <div class="mov-meta">${escapar(m.categoriaNome)} · ${formatarData(m.data)}</div>
            </div>
            <span class="mov-valor">${formatarMoeda(m.valor)}</span>
        </div>
    `).join('');
}

function preencherMetasResumo(metas) {
    const container = document.getElementById('listaMetasResumo');
    if (!metas || metas.length === 0) {
        container.innerHTML = '<div class="vazio">Nenhuma meta cadastrada.</div>';
        return;
    }
    container.innerHTML = metas.map(m => `
        <div class="metas-resumo-item">
            <div class="metas-resumo-topo">
                <span>${escapar(m.descricao)}</span>
                <strong>${Number(m.progressoPercentual).toFixed(0)}%</strong>
            </div>
            <div class="barra-progresso">
                <div class="barra-progresso-preenchida" style="width:${m.progressoPercentual}%"></div>
            </div>
        </div>
    `).join('');
}

function renderizarGraficos(dados) {
    desenharGrafico('graficoBarras', 'bar', {
        labels: dados.evolucaoMensal.map(p => p.mes),
        datasets: [
            { label: 'Receitas', data: dados.evolucaoMensal.map(p => p.receitas), backgroundColor: '#16a34a', borderRadius: 6 },
            { label: 'Despesas', data: dados.evolucaoMensal.map(p => p.despesas), backgroundColor: '#dc2626', borderRadius: 6 }
        ]
    }, opcoesBarras());

    const pizza = dados.despesasPorCategoria;
    if (pizza && pizza.length > 0) {
        desenharGrafico('graficoPizza', 'doughnut', {
            labels: pizza.map(f => f.categoria),
            datasets: [{
                data: pizza.map(f => f.total),
                backgroundColor: pizza.map(f => f.cor),
                borderWidth: 2, borderColor: '#fff'
            }]
        }, opcoesPizza());
    } else {
        limparGrafico('graficoPizza');
    }

    desenharGrafico('graficoLinha', 'line', {
        labels: dados.evolucaoSaldo.map(p => p.mes),
        datasets: [{
            label: 'Saldo acumulado',
            data: dados.evolucaoSaldo.map(p => p.saldoAcumulado),
            borderColor: '#4f46e5', backgroundColor: 'rgba(79,70,229,.12)',
            fill: true, tension: .35, pointRadius: 4, pointBackgroundColor: '#4f46e5'
        }]
    }, opcoesLinha());
}

function desenharGrafico(id, tipo, data, options) {
    const ctx = document.getElementById(id);
    if (graficos[id]) graficos[id].destroy();
    graficos[id] = new Chart(ctx, { type: tipo, data, options });
}

function limparGrafico(id) {
    if (graficos[id]) { graficos[id].destroy(); delete graficos[id]; }
    const ctx = document.getElementById(id);
    ctx.getContext('2d').clearRect(0, 0, ctx.width, ctx.height);
}

function opcoesBarras() {
    return {
        responsive: true, maintainAspectRatio: false,
        plugins: { legend: { position: 'bottom' } },
        scales: { y: { beginAtZero: true, ticks: { callback: v => 'R$ ' + v } } }
    };
}
function opcoesPizza() {
    return {
        responsive: true, maintainAspectRatio: false,
        plugins: {
            legend: { position: 'bottom' },
            tooltip: { callbacks: { label: c => `${c.label}: ${formatarMoeda(c.raw)}` } }
        }
    };
}
function opcoesLinha() {
    return {
        responsive: true, maintainAspectRatio: false,
        plugins: { legend: { display: false },
            tooltip: { callbacks: { label: c => formatarMoeda(c.raw) } } },
        scales: { y: { ticks: { callback: v => 'R$ ' + v } } }
    };
}

async function carregarReceitas() {
    try {
        const receitas = await Api.listarReceitas();
        renderizarTabelaMovimentacoes('tabelaReceitas', receitas, 'receita');
    } catch (erro) { notificar(erro.message, 'erro'); }
}

async function carregarDespesas() {
    try {
        const despesas = await Api.listarDespesas();
        renderizarTabelaMovimentacoes('tabelaDespesas', despesas, 'despesa');
    } catch (erro) { notificar(erro.message, 'erro'); }
}

function renderizarTabelaMovimentacoes(idTabela, lista, tipo) {
    const corpo = document.getElementById(idTabela);
    if (!lista || lista.length === 0) {
        corpo.innerHTML = `<tr><td colspan="5" class="vazio">Nenhum registro encontrado.</td></tr>`;
        return;
    }
    const classeValor = tipo === 'receita' ? 'valor-positivo' : 'valor-negativo';
    corpo.innerHTML = lista.map(m => `
        <tr>
            <td>${escapar(m.descricao)}</td>
            <td><span class="etiqueta-categoria" style="background:${m.categoriaCor}22;color:${m.categoriaCor}">
                <span class="ponto-categoria" style="background:${m.categoriaCor}"></span>${escapar(m.categoriaNome)}</span></td>
            <td>${formatarData(m.data)}</td>
            <td class="txt-direita ${classeValor}">${formatarMoeda(m.valor)}</td>
            <td class="txt-direita">
                <button class="btn-icone" onclick='editarMovimentacao("${tipo}", ${JSON.stringify(m)})'><i class="bi bi-pencil"></i></button>
                <button class="btn-icone excluir" onclick="excluirMovimentacao('${tipo}', ${m.id})"><i class="bi bi-trash"></i></button>
            </td>
        </tr>
    `).join('');
}

async function carregarCategorias() {
    try {
        cacheCategorias = await Api.listarCategorias();
        const corpo = document.getElementById('tabelaCategorias');
        if (cacheCategorias.length === 0) {
            corpo.innerHTML = `<tr><td colspan="4" class="vazio">Nenhuma categoria cadastrada.</td></tr>`;
            return;
        }
        corpo.innerHTML = cacheCategorias.map(c => `
            <tr>
                <td><span class="ponto-categoria" style="background:${c.cor};width:16px;height:16px"></span></td>
                <td>${escapar(c.nome)}</td>
                <td><span class="etiqueta-tipo ${c.tipo === 'RECEITA' ? 'tipo-receita' : 'tipo-despesa'}">
                    ${c.tipo === 'RECEITA' ? 'Receita' : 'Despesa'}</span></td>
                <td class="txt-direita">
                    <button class="btn-icone" onclick='editarCategoria(${JSON.stringify(c)})'><i class="bi bi-pencil"></i></button>
                    <button class="btn-icone excluir" onclick="removerCategoria(${c.id})"><i class="bi bi-trash"></i></button>
                </td>
            </tr>
        `).join('');
    } catch (erro) { notificar(erro.message, 'erro'); }
}

async function carregarMetas() {
    try {
        const metas = await Api.listarMetas();
        const grade = document.getElementById('gradeMetas');
        if (metas.length === 0) {
            grade.innerHTML = '<div class="vazio">Nenhuma meta cadastrada.</div>';
            return;
        }
        grade.innerHTML = metas.map(m => `
            <div class="cartao-meta">
                <div class="meta-titulo">${escapar(m.descricao)}</div>
                <div class="meta-valores">${formatarMoeda(m.valorAtual)} de ${formatarMoeda(m.valorMeta)}</div>
                <div class="barra-progresso">
                    <div class="barra-progresso-preenchida" style="width:${m.progressoPercentual}%"></div>
                </div>
                <div class="meta-rodape">
                    <span class="meta-percentual">${Number(m.progressoPercentual).toFixed(0)}%</span>
                    ${m.concluida ? '<span class="selo-concluida">Concluída</span>'
                        : `<span class="mov-meta">até ${formatarData(m.dataFinal)}</span>`}
                </div>
                <div class="meta-rodape">
                    <button class="btn-icone" onclick='editarMeta(${JSON.stringify(m)})'><i class="bi bi-pencil"></i> Editar</button>
                    <button class="btn-icone excluir" onclick="removerMeta(${m.id})"><i class="bi bi-trash"></i></button>
                </div>
            </div>
        `).join('');
    } catch (erro) { notificar(erro.message, 'erro'); }
}

function abrirModal(id) { return bootstrap.Modal.getOrCreateInstance(document.getElementById(id)); }
function fecharModal(id) { abrirModal(id).hide(); }

async function abrirModalMovimentacao(tipo, dados) {
    document.getElementById('movimentacaoTipo').value = tipo;
    document.getElementById('tituloModalMovimentacao').textContent =
        (dados ? 'Editar ' : 'Nova ') + (tipo === 'receita' ? 'receita' : 'despesa');

    const tipoCategoria = tipo === 'receita' ? 'RECEITA' : 'DESPESA';
    const categorias = await Api.listarCategorias(tipoCategoria);
    const select = document.getElementById('movimentacaoCategoria');
    select.innerHTML = categorias.length
        ? categorias.map(c => `<option value="${c.id}">${escapar(c.nome)}</option>`).join('')
        : '<option value="">Cadastre uma categoria primeiro</option>';

    document.getElementById('movimentacaoId').value = dados ? dados.id : '';
    document.getElementById('movimentacaoDescricao').value = dados ? dados.descricao : '';
    document.getElementById('movimentacaoValor').value = dados ? dados.valor : '';
    document.getElementById('movimentacaoData').value = dados ? dados.data : hoje();
    if (dados) document.getElementById('movimentacaoCategoria').value = dados.categoriaId;

    abrirModal('modalMovimentacao').show();
}

function editarMovimentacao(tipo, dados) { abrirModalMovimentacao(tipo, dados); }

async function excluirMovimentacao(tipo, id) {
    if (!confirm('Deseja realmente excluir esta movimentação?')) return;
    try {
        if (tipo === 'receita') await Api.excluirReceita(id);
        else await Api.excluirDespesa(id);
        notificar('Movimentação excluída.', 'sucesso');
        tipo === 'receita' ? carregarReceitas() : carregarDespesas();
    } catch (erro) { notificar(erro.message, 'erro'); }
}

function abrirModalCategoria(dados) {
    document.getElementById('tituloModalCategoria').textContent = dados ? 'Editar categoria' : 'Nova categoria';
    document.getElementById('categoriaId').value = dados ? dados.id : '';
    document.getElementById('categoriaNome').value = dados ? dados.nome : '';
    document.getElementById('categoriaTipo').value = dados ? dados.tipo : 'RECEITA';
    document.getElementById('categoriaCor').value = dados ? dados.cor : '#4E79A7';
    abrirModal('modalCategoria').show();
}
function editarCategoria(dados) { abrirModalCategoria(dados); }

async function removerCategoria(id) {
    if (!confirm('Excluir esta categoria? Movimentações vinculadas podem impedir a exclusão.')) return;
    try {
        await Api.excluirCategoria(id);
        notificar('Categoria excluída.', 'sucesso');
        carregarCategorias();
    } catch (erro) { notificar(erro.message, 'erro'); }
}

function abrirModalMeta(dados) {
    document.getElementById('tituloModalMeta').textContent = dados ? 'Editar meta' : 'Nova meta';
    document.getElementById('metaId').value = dados ? dados.id : '';
    document.getElementById('metaDescricao').value = dados ? dados.descricao : '';
    document.getElementById('metaValorMeta').value = dados ? dados.valorMeta : '';
    document.getElementById('metaValorAtual').value = dados ? dados.valorAtual : '';
    document.getElementById('metaDataInicial').value = dados ? dados.dataInicial : hoje();
    document.getElementById('metaDataFinal').value = dados ? dados.dataFinal : hoje();
    abrirModal('modalMeta').show();
}
function editarMeta(dados) { abrirModalMeta(dados); }

async function removerMeta(id) {
    if (!confirm('Deseja realmente excluir esta meta?')) return;
    try {
        await Api.excluirMeta(id);
        notificar('Meta excluída.', 'sucesso');
        carregarMetas();
    } catch (erro) { notificar(erro.message, 'erro'); }
}

function configurarFormularios() {
    document.getElementById('formularioMovimentacao').addEventListener('submit', async (e) => {
        e.preventDefault();
        const tipo = document.getElementById('movimentacaoTipo').value;
        const id = document.getElementById('movimentacaoId').value;
        const dados = {
            descricao: document.getElementById('movimentacaoDescricao').value.trim(),
            valor: parseFloat(document.getElementById('movimentacaoValor').value),
            data: document.getElementById('movimentacaoData').value,
            categoriaId: parseInt(document.getElementById('movimentacaoCategoria').value)
        };
        try {
            if (tipo === 'receita') {
                id ? await Api.atualizarReceita(id, dados) : await Api.criarReceita(dados);
            } else {
                id ? await Api.atualizarDespesa(id, dados) : await Api.criarDespesa(dados);
            }
            fecharModal('modalMovimentacao');
            notificar('Movimentação salva.', 'sucesso');
            tipo === 'receita' ? carregarReceitas() : carregarDespesas();
        } catch (erro) { notificar(erro.message, 'erro'); }
    });

    document.getElementById('formularioCategoria').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('categoriaId').value;
        const dados = {
            nome: document.getElementById('categoriaNome').value.trim(),
            tipo: document.getElementById('categoriaTipo').value,
            cor: document.getElementById('categoriaCor').value
        };
        try {
            id ? await Api.atualizarCategoria(id, dados) : await Api.criarCategoria(dados);
            fecharModal('modalCategoria');
            notificar('Categoria salva.', 'sucesso');
            carregarCategorias();
        } catch (erro) { notificar(erro.message, 'erro'); }
    });

    document.getElementById('formularioMeta').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('metaId').value;
        const dados = {
            descricao: document.getElementById('metaDescricao').value.trim(),
            valorMeta: parseFloat(document.getElementById('metaValorMeta').value),
            valorAtual: parseFloat(document.getElementById('metaValorAtual').value),
            dataInicial: document.getElementById('metaDataInicial').value,
            dataFinal: document.getElementById('metaDataFinal').value
        };
        try {
            id ? await Api.atualizarMeta(id, dados) : await Api.criarMeta(dados);
            fecharModal('modalMeta');
            notificar('Meta salva.', 'sucesso');
            carregarMetas();
        } catch (erro) { notificar(erro.message, 'erro'); }
    });
}

function prepararFiltroRelatorio() {
    const meses = ['Janeiro','Fevereiro','Março','Abril','Maio','Junho',
        'Julho','Agosto','Setembro','Outubro','Novembro','Dezembro'];
    const selectMes = document.getElementById('relatorioMes');
    const selectAno = document.getElementById('relatorioAno');
    const agora = new Date();

    selectMes.innerHTML = meses.map((m, i) =>
        `<option value="${i + 1}" ${i === agora.getMonth() ? 'selected' : ''}>${m}</option>`).join('');
    let anos = '';
    for (let a = agora.getFullYear(); a >= agora.getFullYear() - 4; a--) {
        anos += `<option value="${a}">${a}</option>`;
    }
    selectAno.innerHTML = anos;

    document.getElementById('botaoGerarRelatorio').addEventListener('click', gerarRelatorio);
}

async function gerarRelatorio() {
    const ano = document.getElementById('relatorioAno').value;
    const mes = document.getElementById('relatorioMes').value;
    try {
        const r = await Api.relatorioMensal(ano, mes);
        const variacaoClasse = Number(r.variacaoEmRelacaoMesAnterior) >= 0 ? 'variacao-positiva' : 'variacao-negativa';
        const sinal = Number(r.variacaoEmRelacaoMesAnterior) >= 0 ? '+' : '';

        const listaDespesas = (r.maioresDespesas || []).map(f => `
            <div class="linha-movimentacao">
                <span class="ponto-categoria" style="background:${f.cor}"></span>
                <div class="mov-descricao">${escapar(f.categoria)}</div>
                <span class="mov-valor valor-negativo">${formatarMoeda(f.total)}</span>
            </div>`).join('') || '<div class="vazio">Sem despesas no período.</div>';

        const listaReceitas = (r.maioresReceitas || []).map(f => `
            <div class="linha-movimentacao">
                <span class="ponto-categoria" style="background:${f.cor}"></span>
                <div class="mov-descricao">${escapar(f.categoria)}</div>
                <span class="mov-valor valor-positivo">${formatarMoeda(f.total)}</span>
            </div>`).join('') || '<div class="vazio">Sem receitas no período.</div>';

        document.getElementById('conteudoRelatorio').innerHTML = `
            <h3 class="painel-titulo" style="margin-bottom:16px">${r.mesReferencia}</h3>
            <div class="relatorio-cartoes">
                <div class="relatorio-cartao"><span class="rotulo">Receitas</span>
                    <span class="valor valor-positivo">${formatarMoeda(r.totalReceitas)}</span></div>
                <div class="relatorio-cartao"><span class="rotulo">Despesas</span>
                    <span class="valor valor-negativo">${formatarMoeda(r.totalDespesas)}</span></div>
                <div class="relatorio-cartao"><span class="rotulo">Saldo final</span>
                    <span class="valor">${formatarMoeda(r.saldoFinal)}</span></div>
            </div>
            <div class="relatorio-cartao" style="margin-bottom:20px;text-align:left">
                <span class="rotulo">Comparativo com o mês anterior</span><br>
                Saldo anterior: <strong>${formatarMoeda(r.saldoMesAnterior)}</strong> ·
                Variação: <strong class="${variacaoClasse}">${sinal}${formatarMoeda(r.variacaoEmRelacaoMesAnterior)}</strong>
            </div>
            <div class="grade-inferior">
                <div class="painel"><h3 class="painel-titulo">Categorias que mais gastaram</h3>${listaDespesas}</div>
                <div class="painel"><h3 class="painel-titulo">Maiores fontes de receita</h3>${listaReceitas}</div>
            </div>`;
    } catch (erro) { notificar(erro.message, 'erro'); }
}

function hoje() { return new Date().toISOString().split('T')[0]; }

function escapar(texto) {
    const div = document.createElement('div');
    div.textContent = texto == null ? '' : texto;
    return div.innerHTML;
}

let temporizadorNotificacao;
function notificar(mensagem, tipo = 'sucesso') {
    const el = document.getElementById('notificacao');
    el.textContent = mensagem;
    el.className = 'notificacao visivel ' + tipo;
    clearTimeout(temporizadorNotificacao);
    temporizadorNotificacao = setTimeout(() => el.classList.remove('visivel'), 3200);
}
