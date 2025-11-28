# 📄 Página HTML de Redefinição de Senha

## 🎯 Visão Geral

Agora você tem uma **página HTML completa** onde o usuário pode digitar a nova senha quando clicar no link do email.

## 📁 Arquivos Criados/Atualizados

### 1. Página HTML com Formulário
**Arquivo:** `src/main/resources/templates/resetPasswordForm.html`

**Funcionalidades:**
- ✅ Formulário para digitar nova senha
- ✅ Campo de confirmação de senha
- ✅ Botão "Mostrar/Ocultar senha"
- ✅ Validação em tempo real
- ✅ Validação de requisitos de senha
- ✅ Mensagens de erro e sucesso
- ✅ Loading spinner durante envio
- ✅ Design responsivo e moderno
- ✅ Redirecionamento automático após sucesso

### 2. Controller Atualizado
**Arquivo:** `PasswordResetController_ATUALIZADO.java` (substitui o anterior)

**Mudança principal:**
```java
@GetMapping("/confirm")
public String showResetPasswordPage(@RequestParam String token, Model model) {
    // Valida o token
    passwordResetService.validatePasswordResetToken(token);
    
    // Passa o token para a página
    model.addAttribute("token", token);
    
    // Renderiza a página com formulário
    return "resetPasswordForm";
}
```

## 🔄 Fluxo Completo

### 1. Usuário Solicita Redefinição
```
Usuário → Clica "Esqueci minha senha"
       → Digita email
       → Recebe email
```

### 2. Usuário Clica no Link do Email
```
Link: http://localhost:8082/auth/password-reset/confirm?token=ABC123...

↓

Abre página HTML com formulário
```

### 3. Usuário Preenche o Formulário
```
- Digite nova senha: ********
- Confirme nova senha: ********
- [Mostrar senhas] ☐
- Botão: [Redefinir Senha]
```

### 4. Sistema Valida e Atualiza
```
JavaScript → Valida senhas
          → Envia POST /auth/password-reset/confirm
          → Mostra mensagem de sucesso
          → Redireciona para /login
```

## 🎨 Recursos da Página HTML

### Validações Implementadas

1. **Senhas Coincidem**
   - Verifica se senha e confirmação são iguais

2. **Requisitos de Senha**
   - Mínimo 8 caracteres
   - Letra maiúscula
   - Letra minúscula
   - Número
   - Caractere especial (@$!%*?&#)

3. **Token Válido**
   - Verifica se token existe
   - Valida no backend antes de mostrar formulário

### Interface do Usuário

```
┌─────────────────────────────────────┐
│         🔐 Petfy                    │
│      Redefinir Senha                │
├─────────────────────────────────────┤
│                                     │
│  Nova Senha                         │
│  [________________]                 │
│                                     │
│  Confirmar Nova Senha               │
│  [________________]                 │
│                                     │
│  ☐ Mostrar senhas                   │
│                                     │
│  A senha deve conter:               │
│  ✓ Mínimo de 8 caracteres          │
│  ✓ Letra maiúscula (A-Z)           │
│  ✓ Letra minúscula (a-z)           │
│  ✓ Número (0-9)                    │
│  ✓ Caractere especial              │
│                                     │
│  [  Redefinir Senha  ]             │
│                                     │
└─────────────────────────────────────┘
```

## 🔧 Como Implementar

### Passo 1: Copiar Arquivos

1. **Copie a página HTML:**
   ```
   src/main/resources/templates/resetPasswordForm.html
   ```

2. **Substitua o controller:**
   - Copie o conteúdo de `PasswordResetController_ATUALIZADO.java`
   - Cole em `src/main/java/br/com/petfy/ms_authentication/controller/PasswordResetController.java`

### Passo 2: Recompilar

```bash
mvn clean install
```

### Passo 3: Reiniciar

```bash
mvn spring-boot:run
```

## 🧪 Como Testar

### Teste 1: Solicitar Redefinição

```bash
curl -X POST http://localhost:8082/auth/password-reset/request \
  -H "Content-Type: application/json" \
  -d '{"email": "seu-email@exemplo.com"}'
```

### Teste 2: Verificar Email

Você receberá um email com link similar a:
```
http://localhost:8082/auth/password-reset/confirm?token=ABC123XYZ...
```

### Teste 3: Clicar no Link

- Abre a página HTML com formulário
- Digite a nova senha: `NovaSenha@123`
- Confirme a senha: `NovaSenha@123`
- Clique em "Redefinir Senha"

### Teste 4: Verificar Sucesso

- Mensagem verde: "Senha redefinida com sucesso!"
- Redirecionamento automático para `/login`
- Faça login com a nova senha

## 🎯 Validações da Página

### Validação Client-Side (JavaScript)

```javascript
// Verifica se senhas coincidem
if (newPassword !== confirmPassword) {
    showError('As senhas não coincidem!');
    return;
}

// Valida requisitos de senha
const regex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#])[A-Za-z\d@$!%*?&#]{8,}$/;
if (!regex.test(newPassword)) {
    showError('A senha não atende aos requisitos!');
    return;
}
```

### Validação Server-Side (Java)

```java
@Pattern(
    regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$",
    message = "A senha deve ter pelo menos 8 caracteres..."
)
String newPassword
```

## 🔒 Segurança

### Medidas Implementadas

1. **Token no Hidden Input**
   - Token não fica visível na URL após submit
   - Enviado via POST no corpo da requisição

2. **Validação Dupla**
   - Client-side (JavaScript) - UX rápida
   - Server-side (Java) - Segurança garantida

3. **HTTPS Recomendado**
   - Use HTTPS em produção
   - Protege senha durante transmissão

4. **Autocomplete Desabilitado**
   - `autocomplete="new-password"`
   - Previne preenchimento automático

## 📱 Responsividade

A página é **totalmente responsiva** e funciona em:

- 💻 Desktop
- 📱 Mobile
- 📱 Tablet

## 🎨 Personalização

### Alterar Cores

No arquivo `resetPasswordForm.html`, localize:

```css
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
```

Altere para suas cores:

```css
background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
```

### Alterar Logo

Localize:

```html
<h1>🔐 Petfy</h1>
```

Substitua por:

```html
<img src="/logo.png" alt="Logo">
```

### Alterar Redirecionamento

Localize:

```javascript
window.location.href = '/login';
```

Altere para:

```javascript
window.location.href = 'https://seusite.com/login';
```

## ❓ Perguntas Frequentes

### 1. A página não abre quando clico no link

**Verifique:**
- Controller está atualizado?
- Arquivo `resetPasswordForm.html` está em `templates/`?
- Aplicação foi reiniciada?

### 2. Formulário não envia

**Verifique:**
- Console do navegador (F12) para erros JavaScript
- Endpoint POST `/auth/password-reset/confirm` está funcionando
- Token é válido

### 3. Erro "Token inválido"

**Causas:**
- Token expirou (15 minutos)
- Token já foi usado
- Token foi revogado

**Solução:**
- Solicite nova redefinição

### 4. Senha não atende requisitos

**Exemplo de senha válida:**
```
SenhaForte@123
Petfy2024!
Minha$enha99
```

**Exemplo de senha inválida:**
```
senha123      (sem maiúscula, sem especial)
SENHA123      (sem minúscula, sem especial)
Senha         (sem número, sem especial)
Senha123      (sem especial)
```

## 🚀 Próximos Passos

1. **Teste a página** - Clique no link do email
2. **Personalize o design** - Altere cores/logo
3. **Configure HTTPS** - Para produção
4. **Adicione analytics** - Para monitorar uso

## 📞 Suporte

Se tiver problemas:

1. Verifique console do navegador (F12)
2. Verifique logs do servidor
3. Teste endpoints com cURL
4. Consulte `IMPLEMENTACAO_REDEFINICAO_SENHA.md`

---

**Versão:** 2.0  
**Data:** Novembro 2024  
**Status:** ✅ Pronto para uso
