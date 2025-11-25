/**
 * Adiciona um "escutador" que espera o conteúdo da página (DOM) carregar
 * antes de executar o nosso código.
 */
document.addEventListener("DOMContentLoaded", () => {

    const formLogin = document.getElementById("form-login");
    const mensagemStatus = document.getElementById("mensagem-status");

    formLogin.addEventListener("submit", async (event) => {
        event.preventDefault();

        mensagemStatus.innerHTML = "";
        mensagemStatus.style.color = "red";

        const login = document.getElementById("email")?.value.trim();
        const senha = document.getElementById("senha")?.value.trim();

        if (!login || !senha) {
            mensagemStatus.innerHTML = "Preencha seu e-mail e senha.";
            return;
        }

        const dadosLogin = {
            login: login,
            password: senha
        };

        try {

            const response = await fetch("http://localhost:8082/auth/login", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(dadosLogin)
            });

            // SUCESSO (status 200)
            if (response.ok) {
                const responseData = await response.json();
                const token = responseData.token;

                if (token) {
                    localStorage.setItem('petfy_jwt_token', token);

                    mensagemStatus.innerHTML = "Login efetuado com sucesso! Redirecionando...";
                    mensagemStatus.style.color = "green";

                    window.location.href = "tela-inicio.html";
                } else {
                    mensagemStatus.innerHTML = "Token não recebido. Verifique o backend.";
                }

                return;
            }

            // -----------------------------------------
            // ERROS 400 / 401 / 403 → CREDENCIAIS INVÁLIDAS
            // -----------------------------------------

            let errorMessage = "Erro ao efetuar login.";

            try {
                const errorData = await response.json();
                errorMessage = errorData.message || errorMessage;
            } catch (e) {
                // Se não tiver JSON, usa as mensagens padrão
                if (response.status === 401) errorMessage = "E-mail ou senha incorretos.";
                if (response.status === 400) errorMessage = "Dados enviados são inválidos.";
            }

            mensagemStatus.innerHTML = errorMessage;


        } catch (error) {
            console.error("Erro na requisição:", error);
            mensagemStatus.innerHTML = "Erro de conexão com o servidor.";
        }
    });
});
