document.addEventListener("DOMContentLoaded", () => {
  const form = document.getElementById("formProntuario");

  form.addEventListener("submit", async (e) => {
    e.preventDefault();

    // Monta objeto com todos os dados
    const prontuario = {
      especie: document.getElementById("especie").value,
      paciente: document.getElementById("paciente").value,
      peso: document.getElementById("peso").value,
      temperatura: document.getElementById("temperatura").value,
      freqCardiaca: document.getElementById("freqCardiaca").value,
      sinaisClinicos: document.getElementById("sinaisClinicos").value,
      diagnostico: document.getElementById("diagnostico").value,
      procedimentos: document.getElementById("procedimentos").value,
      evolucaoClinica: document.getElementById("evolucaoClinica").value,
      vacina: document.getElementById("vacina").value,
      exame: document.getElementById("exame").value,
      prescricao: document.getElementById("prescricao").value,
      data: new Date().toISOString()
    };

    console.log("📋 Prontuário preenchido:", prontuario);

    // === Simulação de envio ao banco (API REST) ===
    try {
      const response = await fetch("http://localhost:3000/prontuarios", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(prontuario)
      });

      if (response.ok) {
        alert("✅ Prontuário salvo com sucesso!");
        form.reset();
      } else {
        alert("❌ Erro ao salvar no banco.");
      }
    } catch (error) {
      console.error("Erro:", error);
      alert("⚠️ Não foi possível conectar ao servidor.");
    }
  });
});
