document.addEventListener("DOMContentLoaded", () => {
  // Simulação dos dados vindos do "banco de dados"
  const veterinario = {
    nome: "Ana Souza",
    crmv: "CRMV-SP 12345",
    email: "anasousa@mail.com",
    local: "Cobasi Av. Atlântica",
    foto: "./img/vet.png"
  };

  // Preenchendo os elementos da tela
  document.getElementById("vetNome").textContent = veterinario.nome;
  document.getElementById("vetCrmv").textContent = veterinario.crmv;
  document.getElementById("vetEmail").textContent = veterinario.email;
  document.getElementById("vetLocal").textContent = veterinario.local;
  document.getElementById("fotoPerfil").src = veterinario.foto;
});
