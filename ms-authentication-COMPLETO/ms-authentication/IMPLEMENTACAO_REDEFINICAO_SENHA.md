# Implementação de Redefinição de Senha

## 📋 Visão Geral

Esta documentação descreve a implementação da funcionalidade de **redefinição de senha** para o microserviço de autenticação. A implementação foi feita criando **apenas novos arquivos**, sem modificar o código existente.

## 📁 Arquivos Criados

### 1. DTOs (Data Transfer Objects)

#### `ForgotPasswordRequestDTO.java`
```java
package br.com.petfy.ms_authentication.dto;

public record ForgotPasswordRequestDTO(
    @NotBlank @Email String email
)
```
**Localização:** `src/main/java/br/com/petfy/ms_authentication/dto/`

**Propósito:** Recebe o email do usuário que deseja redefinir a senha.

---

#### `ResetPasswordRequestDTO.java`
```java
package br.com.petfy.ms_authentication.dto;

public record ResetPasswordRequestDTO(
    @NotBlank String token,
    @NotBlank @Pattern(...) String newPassword
)
```
**Localização:** `src/main/java/br/com/petfy/ms_authentication/dto/`

**Propósito:** Recebe o token e a nova senha para redefinição.

**Validação de Senha:**
- Mínimo 8 caracteres
- Pelo menos 1 letra maiúscula
- Pelo menos 1 letra minúscula
- Pelo menos 1 número
- Pelo menos 1 caractere especial (@$!%*?&#)

---

#### `PasswordResetResponseDTO.java`
```java
package br.com.petfy.ms_authentication.dto;

public record PasswordResetResponseDTO(
    String message,
    boolean success
)
```
**Localização:** `src/main/java/br/com/petfy/ms_authentication/dto/`

**Propósito:** Resposta padrão para os endpoints de redefinição.

---

### 2. Email Context

#### `PasswordResetEmailContext.java`
**Localização:** `src/main/java/br/com/petfy/ms_authentication/mailing/`

**Propósito:** Contexto para construção do email de redefinição de senha.

**Funcionalidades:**
- Define template HTML do email
- Constrói URL de redefinição com token
- Configura assunto e destinatário

---

### 3. Service Layer

#### `PasswordResetService.java`
**Localização:** `src/main/java/br/com/petfy/ms_authentication/service/`

**Métodos Principais:**

1. **`requestPasswordReset(String email)`**
   - Valida se o email existe
   - Cria token seguro
   - Envia email com link de redefinição
   - Por segurança, não revela se o email existe ou não

2. **`validatePasswordResetToken(String token)`**
   - Valida se o token existe
   - Verifica se não está expirado
   - Verifica se não foi revogado
   - Valida associação com usuário

3. **`getUserByPasswordResetToken(String token)`**
   - Busca usuário associado ao token

4. **`resetPassword(String token, String newPassword)`**
   - Valida o token
   - Criptografa a nova senha
   - Atualiza senha no banco
   - Remove o token (uso único)

---

### 4. Controller Layer

#### `PasswordResetController.java`
**Localização:** `src/main/java/br/com/petfy/ms_authentication/controller/`

**Endpoints:**

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/auth/password-reset/request` | Solicita redefinição de senha |
| GET | `/auth/password-reset/validate` | Valida token (opcional) |
| POST | `/auth/password-reset/confirm` | Redefine a senha |
| GET | `/auth/password-reset/confirm` | Página HTML de confirmação |

---

### 5. Templates HTML

#### `password-reset.html`
**Localização:** `src/main/resources/templates/mailing/`

**Propósito:** Template do email enviado ao usuário com link de redefinição.

**Conteúdo:**
- Saudação personalizada
- Botão para redefinir senha
- Aviso de expiração (15 minutos)
- Instruções de segurança

---

#### `passwordResetSuccessful.html`
**Localização:** `src/main/resources/templates/`

**Propósito:** Página de confirmação após redefinição bem-sucedida.

**Conteúdo:**
- Mensagem de sucesso
- Botão para ir ao login

---

## 🔌 API Endpoints

### 1. Solicitar Redefinição de Senha

**Endpoint:** `POST /auth/password-reset/request`

**Request:**
```json
{
  "email": "usuario@exemplo.com"
}
```

**Response (200 OK):**
```json
{
  "message": "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha.",
  "success": true
}
```

**Exemplo cURL:**
```bash
curl -X POST http://localhost:8080/auth/password-reset/request \
  -H "Content-Type: application/json" \
  -d '{"email": "usuario@exemplo.com"}'
```

---

### 2. Validar Token (Opcional)

**Endpoint:** `GET /auth/password-reset/validate?token={token}`

**Response (200 OK):**
```json
{
  "message": "Token válido",
  "success": true
}
```

**Response (400 Bad Request):**
```json
{
  "message": "Token expirou",
  "success": false
}
```

**Exemplo cURL:**
```bash
curl -X GET "http://localhost:8080/auth/password-reset/validate?token=ABC123..."
```

---

### 3. Redefinir Senha

**Endpoint:** `POST /auth/password-reset/confirm`

**Request:**
```json
{
  "token": "ABC123XYZ...",
  "newPassword": "NovaSenha@123"
}
```

**Response (200 OK):**
```json
{
  "message": "Senha redefinida com sucesso!",
  "success": true
}
```

**Response (400 Bad Request):**
```json
{
  "message": "Erro ao redefinir senha: Token não encontrado ou inválido",
  "success": false
}
```

**Exemplo cURL:**
```bash
curl -X POST http://localhost:8080/auth/password-reset/confirm \
  -H "Content-Type: application/json" \
  -d '{
    "token": "ABC123XYZ...",
    "newPassword": "NovaSenha@123"
  }'
```

---

## 🔒 Segurança

### Medidas Implementadas

1. **Tokens Seguros**
   - Gerados com `BytesKeyGenerator.secureRandom(64)`
   - Codificados em Base64 URL-safe
   - Únicos no banco de dados

2. **Expiração**
   - Tokens expiram em 15 minutos (configurável)
   - Validação automática de expiração

3. **Uso Único**
   - Tokens são removidos após uso
   - Não podem ser reutilizados

4. **Validação de Senha**
   - Regex forte para complexidade
   - Criptografia BCrypt

5. **Privacidade**
   - Não revela se email existe
   - Logs internos para auditoria

6. **Revogação**
   - Suporte a tokens revogados
   - Validação de status

---

## ⚙️ Configuração

### application.properties

```properties
# Tempo de validade do token em minutos (padrão: 15)
secure.token.validity.minutes=15

# URL base da aplicação (para construir links no email)
app.base-url=http://localhost:8080

# Configurações de email (já existentes no projeto)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=seu-email@gmail.com
spring.mail.password=sua-senha-app
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

---

## 🔄 Fluxo de Funcionamento

### Diagrama de Sequência

```
Usuário                Frontend              Backend                Email
  |                       |                     |                     |
  |-- Esqueci senha ----->|                     |                     |
  |                       |-- POST /request --->|                     |
  |                       |                     |-- Cria token ------>|
  |                       |                     |                     |
  |                       |<--- 200 OK ---------|                     |
  |<-- Mensagem ----------|                     |                     |
  |                                             |-- Envia email ----->|
  |<------------------------------------------- Email com link -------|
  |                                                                   |
  |-- Clica no link ----------------------------------------------------->|
  |                       |                     |                     |
  |-- Digite nova senha -->|                     |                     |
  |                       |-- POST /confirm --->|                     |
  |                       |                     |-- Valida token -----|
  |                       |                     |-- Atualiza senha ---|
  |                       |                     |-- Remove token -----|
  |                       |<--- 200 OK ---------|                     |
  |<-- Senha alterada ----|                     |                     |
```

---

## 🧪 Como Testar

### 1. Teste Manual via cURL

```bash
# 1. Solicitar redefinição
curl -X POST http://localhost:8080/auth/password-reset/request \
  -H "Content-Type: application/json" \
  -d '{"email": "seu-email@exemplo.com"}'

# 2. Verificar email recebido e copiar o token

# 3. Validar token (opcional)
curl -X GET "http://localhost:8080/auth/password-reset/validate?token=SEU_TOKEN"

# 4. Redefinir senha
curl -X POST http://localhost:8080/auth/password-reset/confirm \
  -H "Content-Type: application/json" \
  -d '{
    "token": "SEU_TOKEN",
    "newPassword": "NovaSenha@123"
  }'
```

### 2. Teste via Postman

Importe a collection com os endpoints acima.

### 3. Teste Unitário (Sugestão)

Crie testes em `src/test/java/`:

```java
@SpringBootTest
class PasswordResetServiceTest {
    
    @Autowired
    private PasswordResetService service;
    
    @Test
    void testRequestPasswordReset() {
        // Implementar teste
    }
}
```

---

## 📊 Banco de Dados

### Tabela Utilizada: `secureTokens`

A funcionalidade utiliza a tabela existente `secureTokens` que já está no projeto:

```sql
CREATE TABLE secure_tokens (
    id UUID PRIMARY KEY,
    token VARCHAR(255) UNIQUE NOT NULL,
    experid_at TIMESTAMP NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    usuario_id UUID NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES users(id)
);
```

**Nenhuma alteração no banco de dados é necessária!**

---

## 🔍 Tratamento de Erros

### Possíveis Erros e Respostas

| Erro | Status | Mensagem |
|------|--------|----------|
| Token inválido | 400 | "Token não encontrado ou inválido" |
| Token expirado | 400 | "Token expirou" |
| Usuário não encontrado | 400 | "Usuário não encontrado" |
| Senha inválida | 400 | "A senha deve ter pelo menos 8 caracteres..." |
| Erro no email | 500 | "Erro ao processar solicitação: [detalhes]" |

---

## 🚀 Como Integrar no Projeto

### Passo 1: Copiar Arquivos

Todos os arquivos criados já estão no diretório correto. Basta compilar o projeto:

```bash
mvn clean install
```

### Passo 2: Configurar application.properties

Adicione/verifique as configurações:

```properties
app.base-url=http://localhost:8080
secure.token.validity.minutes=15
```

### Passo 3: Executar o Projeto

```bash
mvn spring-boot:run
```

### Passo 4: Testar

Use os comandos cURL acima ou acesse via frontend.

---

## 📝 Integração com Frontend

### Exemplo React/JavaScript

```javascript
// 1. Solicitar redefinição
async function requestPasswordReset(email) {
  const response = await fetch('/auth/password-reset/request', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email })
  });
  return await response.json();
}

// 2. Redefinir senha
async function resetPassword(token, newPassword) {
  const response = await fetch('/auth/password-reset/confirm', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ token, newPassword })
  });
  return await response.json();
}

// Uso
await requestPasswordReset('usuario@exemplo.com');
// Usuário recebe email e clica no link
await resetPassword('token-do-email', 'NovaSenha@123');
```

---

## 🎯 Próximos Passos (Melhorias Futuras)

1. **Rate Limiting**
   - Limitar tentativas por IP/email
   - Prevenir abuso

2. **Notificação de Mudança**
   - Enviar email confirmando alteração
   - Alertar sobre atividades suspeitas

3. **Histórico de Senhas**
   - Impedir reutilização de senhas antigas

4. **2FA (Autenticação de Dois Fatores)**
   - Adicionar camada extra de segurança

5. **Interface Web Completa**
   - Criar formulário HTML para redefinir senha
   - Melhorar UX

---

## 📞 Suporte

Para dúvidas ou problemas:
- Consulte esta documentação
- Verifique os logs da aplicação
- Entre em contato com a equipe de desenvolvimento

---

## ✅ Checklist de Implementação

- [x] DTOs criados
- [x] Service implementado
- [x] Controller implementado
- [x] Email context criado
- [x] Templates HTML criados
- [x] Documentação completa
- [x] Validação de senha
- [x] Segurança implementada
- [x] Tratamento de erros
- [ ] Testes unitários (a implementar)
- [ ] Testes de integração (a implementar)

---

**Versão:** 1.0  
**Data:** Novembro 2024  
**Autor:** Equipe de Desenvolvimento Petfy
