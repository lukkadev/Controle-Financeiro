document.addEventListener('DOMContentLoaded', () => {
    if (Api.estaAutenticado()) {
        window.location.href = 'index.html';
        return;
    }

    const alerta = document.getElementById('alerta-autenticacao');

    function mostrarAlerta(mensagem, tipo) {
        alerta.innerHTML = `<div class="msg ${tipo}">${mensagem}</div>`;
    }

    document.getElementById('formulario-login').addEventListener('submit', async (evento) => {
        evento.preventDefault();
        const email = document.getElementById('login-email').value.trim();
        const senha = document.getElementById('login-senha').value;
        try {
            const dados = await Api.login(email, senha);
            Api.salvarSessao(dados);
            window.location.href = 'index.html';
        } catch (erro) {
            mostrarAlerta(erro.message, 'erro');
        }
    });

    document.getElementById('formulario-registro').addEventListener('submit', async (evento) => {
        evento.preventDefault();
        const nome = document.getElementById('registro-nome').value.trim();
        const email = document.getElementById('registro-email').value.trim();
        const senha = document.getElementById('registro-senha').value;
        try {
            const dados = await Api.registrar(nome, email, senha);
            Api.salvarSessao(dados);
            window.location.href = 'index.html';
        } catch (erro) {
            mostrarAlerta(erro.message, 'erro');
        }
    });
});
