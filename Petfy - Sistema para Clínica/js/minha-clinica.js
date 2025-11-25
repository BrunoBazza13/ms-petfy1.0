document.addEventListener("DOMContentLoaded", () => {
  
  // === BOTÃO EDITAR CLÍNICA ===
  const btnEditar = document.querySelector(".btn-editar");
  btnEditar.addEventListener("click", () => {
    alert("Aqui vai abrir o formulário para editar os dados da clínica.");
    // futuramente: abrir modal com os dados preenchidos vindos do banco
  });

  

  // === FUNÇÃO PARA ADICIONAR VET DINAMICAMENTE ===
  function adicionarVeterinario(nome) {
    const listaVets = document.querySelector(".vet-lista");

    const novoBtn = document.createElement("button");
    novoBtn.classList.add("btn-vet");
    novoBtn.textContent = nome;

    listaVets.appendChild(novoBtn);
  }

});

document.addEventListener("DOMContentLoaded", () => {
  const btnCadastrar = document.querySelector(".btn-cadastrar");
  const popup = document.getElementById("popupVet");
  const closeBtn = document.querySelector(".close-btn");
  const form = document.getElementById("formVet");

  // Abrir popup
  btnCadastrar.addEventListener("click", () => {
    popup.style.display = "flex";
  });

  // Fechar popup
  closeBtn.addEventListener("click", () => {
    popup.style.display = "none";
  });

  // Fechar clicando fora do conteúdo
  window.addEventListener("click", (e) => {
    if (e.target === popup) {
      popup.style.display = "none";
    }
  });

  // Captura do formulário
  form.addEventListener("submit", (e) => {
    e.preventDefault();

    const nome = document.getElementById("nomeVet").value;
    const email = document.getElementById("emailVet").value;
    const crmv = document.getElementById("crmvVet").value;

    alert(`Veterinário cadastrado:\nNome: ${nome}\nEmail: ${email}\nCRMV: ${crmv}`);

    form.reset();
    popup.style.display = "none";
  });
});


