// cadastra-veterinario.js

// Espera o DOM estar completamente carregado
document.addEventListener("DOMContentLoaded", () => {

    // Encontra o formulário e a div de mensagens
    const formCadastro = document.getElementById("form-cadastro-veterinario");
    const mensagemStatus = document.getElementById("mensagem-status");

    // Verifica se os elementos existem antes de adicionar eventos
    if (!formCadastro || !mensagemStatus) {
        console.error("Formulário ou div de status não encontrados no DOM!");
        return;
    }

    // Adiciona evento de submit
    formCadastro.addEventListener("submit", async (event) => {
        event.preventDefault(); // evita recarregar a página

        // Limpa mensagens anteriores
        mensagemStatus.innerHTML = "";
        mensagemStatus.style.color = "red"; // cor padrão para erro

        // --- 1. Coleta valores dos campos ---
        const nome = document.getElementById("nome")?.value.trim();
        const login = document.getElementById("login")?.value.trim();
        const senha = document.getElementById("senha")?.value.trim();
        const repetirSenha = document.getElementById("repetir-senha")?.value.trim();
        const crmv = document.getElementById("crmv")?.value.trim();
        const uf = document.getElementById("uf")?.value.trim();

        // --- 2. Valida campos obrigatórios ---
        if (!nome || !login || !senha || !repetirSenha || !crmv) {
            mensagemStatus.innerHTML = "Todos os campos são obrigatórios!";
            return;
        }

        if (senha !== repetirSenha) {
            mensagemStatus.innerHTML = "As senhas não coincidem!";
            return;
        }

        // --- 3. Monta objeto para envio ---
        const dadosVeterinario = {
            nome,
            login,
            password: senha,
            crmv,
            uf: "SP",
            tipoInscricao: 0,
            role: "ADMIN" // substitua se necessário
        };

        // --- 4. Envia para o back-end ---
        try {
            const response = await fetch("http://localhost:8082/auth/cadastro/veterinario", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(dadosVeterinario)
            });

            if (response.ok) {
                // Cadastro realizado com sucesso
                mensagemStatus.innerHTML = "Cadastro realizado com sucesso! Você já pode fazer o login.";
                mensagemStatus.style.color = "green";
                formCadastro.reset();
            } else {
                // Erro retornado pelo back-end
                let errorText = `Erro ${response.status}: Não foi possível completar o cadastro.`;
                try {
                    const errorData = await response.json();
                    if (errorData.message) errorText = `Erro: ${errorData.message}`;
                } catch (err) {
                    console.warn("Não foi possível ler a mensagem de erro do servidor.", err);
                }
                mensagemStatus.innerHTML = errorText;
            }
        } catch (error) {
            console.error("Erro na requisição:", error);
            mensagemStatus.innerHTML = "Não foi possível conectar ao servidor. Tente novamente mais tarde.";
        }
    });
});
