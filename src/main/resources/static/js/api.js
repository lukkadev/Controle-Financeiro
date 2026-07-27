const Api = (() => {
    const BASE = '/api';
    const CHAVE_TOKEN = 'cf_token';
    const CHAVE_USUARIO = 'cf_usuario';

    function salvarSessao(dados) {
        localStorage.setItem(CHAVE_TOKEN, dados.token);
        localStorage.setItem(CHAVE_USUARIO, JSON.stringify({
            id: dados.usuarioId, nome: dados.nome, email: dados.email
        }));
    }

    function obterToken() { return localStorage.getItem(CHAVE_TOKEN); }
    function obterUsuario() {
        const bruto = localStorage.getItem(CHAVE_USUARIO);
        return bruto ? JSON.parse(bruto) : null;
    }
    function encerrarSessao() {
        localStorage.removeItem(CHAVE_TOKEN);
        localStorage.removeItem(CHAVE_USUARIO);
    }
    function estaAutenticado() { return !!obterToken(); }

    async function requisitar(metodo, caminho, corpo) {
        const cabecalhos = { 'Content-Type': 'application/json' };
        const token = obterToken();
        if (token) cabecalhos['Authorization'] = 'Bearer ' + token;

        const resposta = await fetch(BASE + caminho, {
            method: metodo,
            headers: cabecalhos,
            body: corpo ? JSON.stringify(corpo) : undefined
        });

        if (resposta.status === 401 && !caminho.includes('/autenticacao')
                && !caminho.startsWith('/usuarios')) {
            encerrarSessao();
            window.location.href = 'login.html';
            return;
        }

        if (resposta.status === 204) return null;

        const texto = await resposta.text();
        const dados = texto ? JSON.parse(texto) : null;

        if (!resposta.ok) {
            const mensagem = extrairMensagemErro(dados);
            throw new Error(mensagem);
        }
        return dados;
    }

    function extrairMensagemErro(dados) {
        if (!dados) return 'Ocorreu um erro inesperado.';
        if (dados.detalhes && dados.detalhes.length > 0) return dados.detalhes.join(' | ');
        return dados.mensagem || 'Ocorreu um erro inesperado.';
    }

    return {
        salvarSessao, obterUsuario, encerrarSessao, estaAutenticado,

        login: (email, senha) => requisitar('POST', '/autenticacao/login', { email, senha }),
        registrar: (nome, email, senha) => requisitar('POST', '/usuarios', { nome, email, senha }),

        listarCategorias: (tipo) => requisitar('GET', '/categorias' + (tipo ? '?tipo=' + tipo : '')),
        criarCategoria: (dados) => requisitar('POST', '/categorias', dados),
        atualizarCategoria: (id, dados) => requisitar('PUT', '/categorias/' + id, dados),
        excluirCategoria: (id) => requisitar('DELETE', '/categorias/' + id),

        listarReceitas: () => requisitar('GET', '/receitas'),
        criarReceita: (dados) => requisitar('POST', '/receitas', dados),
        atualizarReceita: (id, dados) => requisitar('PUT', '/receitas/' + id, dados),
        excluirReceita: (id) => requisitar('DELETE', '/receitas/' + id),

        listarDespesas: () => requisitar('GET', '/despesas'),
        criarDespesa: (dados) => requisitar('POST', '/despesas', dados),
        atualizarDespesa: (id, dados) => requisitar('PUT', '/despesas/' + id, dados),
        excluirDespesa: (id) => requisitar('DELETE', '/despesas/' + id),

        listarMetas: () => requisitar('GET', '/metas'),
        criarMeta: (dados) => requisitar('POST', '/metas', dados),
        atualizarMeta: (id, dados) => requisitar('PUT', '/metas/' + id, dados),
        excluirMeta: (id) => requisitar('DELETE', '/metas/' + id),

        resumo: () => requisitar('GET', '/dashboard/resumo'),
        graficos: () => requisitar('GET', '/dashboard/graficos'),
        relatorioMensal: (ano, mes) =>
            requisitar('GET', `/dashboard/relatorio-mensal?ano=${ano}&mes=${mes}`)
    };
})();

function formatarMoeda(valor) {
    return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
        .format(Number(valor || 0));
}

function formatarData(iso) {
    if (!iso) return '';
    const [ano, mes, dia] = iso.split('-');
    return `${dia}/${mes}/${ano}`;
}
