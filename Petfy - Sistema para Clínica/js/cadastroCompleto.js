/* ============================================================
    TELA 1 – CADASTRO DO VETERINÁRIO
============================================================ */

document.addEventListener("DOMContentLoaded", function () {

    const formVeterinario = document.getElementById("form-cadastro-veterinario");

    if (formVeterinario) {
        formVeterinario.addEventListener("submit", function (event) {
            event.preventDefault();

            const dadosVet = {
                nomeVeterinario: document.getElementById("nome").value,
                login: document.getElementById("login").value,
                password: document.getElementById("senha").value,
                crmv: document.getElementById("crmv").value,
                uf: "SP",
                role:"ADMIN"
            };

            localStorage.setItem("dadosVeterinario", JSON.stringify(dadosVet));

            console.log("✔ Dados do Veterinário salvos no localStorage:", dadosVet);

            window.location.href = "tela-cadastro-clinica.html";
        });
    }
});


/* ============================================================
    TELA 2 – CARREGAR DADOS DO LOCALSTORAGE
============================================================ */

let dadosVet = null;

(function carregarDadosVeterinario() {
    const salvo = localStorage.getItem("dadosVeterinario");

    if (salvo) {
        dadosVet = JSON.parse(salvo);
        console.log("✔ Dados do Vet recuperados:", dadosVet);
    } else {
        console.warn("❌ Nenhum dado encontrado no localStorage.");
    }
})();


/* ============================================================
    TELA 2 – CADASTRO DA CLÍNICA
============================================================ */

const formClinica = document.querySelector(".cadastro-form");

if (formClinica) {
    formClinica.addEventListener("submit", async function (event) {
        event.preventDefault();

        if (!dadosVet) {
            alert("Erro: Dados do veterinário não encontrados!");
            return;
        }

        // PEGANDO SOMENTE O QUE EXISTE NO SEU HTML
        const dadosClinica = {
            cnpj: document.getElementById("cnpj").value,
            nomeClinica: document.getElementById("nome").value,
            cep: document.getElementById("cep").value,
            logradouro: document.getElementById("logradouro").value,
            numero: document.getElementById("numero").value,
            complemento: document.getElementById("complemento").value,
            telefone: document.getElementById("telefone").value
        };

        // MONTAR JSON COMPLETO QUE VAI PARA O BACKEND
        const dadosCompletos = {
            ...dadosVet,
            ...dadosClinica,
            endereco: {
                cep: dadosClinica.cep,
                logradouro: dadosClinica.logradouro,
                numero: dadosClinica.numero,
                complemento: dadosClinica.complemento
            }
        };

        console.log("📤 JSON enviado pro backend:");
        console.log(JSON.stringify(dadosCompletos, null, 4));


        try {
            const resposta = await fetch("http://localhost:8082/auth/cadastro/veterinario", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(dadosCompletos)
            });

            const resultado = await resposta.text();
            console.log("📥 Retorno do servidor:", resultado);

            if (!resposta.ok) {
                alert("Erro ao cadastrar!");
                return;
            }

            alert("Cadastro realizado com sucesso!");

            localStorage.removeItem("dadosVeterinario");

        } catch (erro) {
            console.error("❌ Erro na requisição:", erro);
            alert("Erro ao cadastrar.");
        }
    });
}
