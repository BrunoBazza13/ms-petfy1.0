# 🔧 Correção do Erro HTTP 403 - Redefinição de Senha

## ❌ Problema

Ao tentar acessar os endpoints de redefinição de senha, você recebe o erro:

```
HTTP ERROR 403
Não tem autorização para ver esta página.
```

## 🔍 Causa

O Spring Security está bloqueando o acesso aos novos endpoints de redefinição de senha porque eles não foram adicionados à lista de endpoints públicos (permitAll) na configuração de segurança.

## ✅ Solução

Você precisa adicionar os endpoints de redefinição de senha à configuração do Spring Security.

### Passo 1: Abrir o arquivo de configuração

Abra o arquivo:
```
src/main/java/br/com/petfy/ms_authentication/infra/security/SecurityConfigurations.java
```

### Passo 2: Adicionar as permissões

Localize a seção `authorizeHttpRequests` (por volta da linha 40) e adicione as seguintes linhas **ANTES** de `.anyRequest().authenticated()`:

```java
.requestMatchers(HttpMethod.POST, "/auth/password-reset/request").permitAll()
.requestMatchers(HttpMethod.GET, "/auth/password-reset/validate").permitAll()
.requestMatchers(HttpMethod.POST, "/auth/password-reset/confirm").permitAll()
.requestMatchers(HttpMethod.GET, "/auth/password-reset/confirm").permitAll()
```

### Passo 3: Código completo atualizado

O método `securityFilterChain` deve ficar assim:

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
    return httpSecurity
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sesssion -> sesssion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(autorize -> autorize
                    .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                    .requestMatchers(HttpMethod.POST, "/auth/crmv").permitAll()
                    .requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
                    .requestMatchers(HttpMethod.POST, "/auth/test").permitAll()
                    .requestMatchers(HttpMethod.POST, "/auth/cadastro/tutor").permitAll()
                    .requestMatchers(HttpMethod.GET, "/auth/register/verify").permitAll()
                    .requestMatchers(HttpMethod.POST, "/auth/cadastro/veterinario").permitAll()
                    .requestMatchers(HttpMethod.POST, "/https://app.cfmv.gov.br/paginas/busca").permitAll()
                    
                    // ========== ENDPOINTS DE REDEFINIÇÃO DE SENHA ==========
                    .requestMatchers(HttpMethod.POST, "/auth/password-reset/request").permitAll()
                    .requestMatchers(HttpMethod.GET, "/auth/password-reset/validate").permitAll()
                    .requestMatchers(HttpMethod.POST, "/auth/password-reset/confirm").permitAll()
                    .requestMatchers(HttpMethod.GET, "/auth/password-reset/confirm").permitAll()
                    // =======================================================
                    
                    .requestMatchers(HttpMethod.POST, "/").hasRole("")
                    .anyRequest().authenticated()
            )
            .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
}
```

### Passo 4: Reiniciar a aplicação

Após fazer a alteração:

1. Pare a aplicação (Ctrl+C)
2. Recompile: `mvn clean install`
3. Execute novamente: `mvn spring-boot:run`

## 🧪 Testar a Correção

### Teste 1: Solicitar Redefinição

```bash
curl -X POST http://localhost:8080/auth/password-reset/request \
  -H "Content-Type: application/json" \
  -d '{"email": "seu-email@exemplo.com"}'
```

**Resultado esperado:** Status 200 OK

### Teste 2: Validar Token

```bash
curl -X GET "http://localhost:8080/auth/password-reset/validate?token=SEU_TOKEN"
```

**Resultado esperado:** Status 200 OK (se token válido) ou 400 (se inválido)

### Teste 3: Redefinir Senha

```bash
curl -X POST http://localhost:8080/auth/password-reset/confirm \
  -H "Content-Type: application/json" \
  -d '{
    "token": "SEU_TOKEN",
    "newPassword": "NovaSenha@123"
  }'
```

**Resultado esperado:** Status 200 OK

## 📝 Explicação Técnica

### Por que isso aconteceu?

O Spring Security, por padrão, bloqueia todos os endpoints que não são explicitamente liberados. Os endpoints de redefinição de senha são **públicos** (não requerem autenticação) porque:

1. O usuário **esqueceu a senha** e não pode fazer login
2. A segurança é garantida pelo **token único** enviado por email
3. O token **expira** em 15 minutos
4. O token é **removido** após uso

### Quais endpoints precisam ser públicos?

| Endpoint | Método | Por quê? |
|----------|--------|----------|
| `/auth/password-reset/request` | POST | Usuário sem login solicita redefinição |
| `/auth/password-reset/validate` | GET | Validação do token (opcional) |
| `/auth/password-reset/confirm` | POST | Confirmação da redefinição com token |
| `/auth/password-reset/confirm` | GET | Página HTML de confirmação |

## 🔒 Segurança

Mesmo sendo endpoints públicos, eles são seguros porque:

✅ **Token único e aleatório** - Gerado com criptografia forte  
✅ **Expiração de 15 minutos** - Token não pode ser usado após expirar  
✅ **Uso único** - Token é removido após uso bem-sucedido  
✅ **Validação de senha forte** - Regex valida complexidade  
✅ **Não revela informações** - Não informa se email existe  
✅ **Logs de auditoria** - Todas as ações são registradas  

## ❓ Perguntas Frequentes

### 1. Por que não proteger com autenticação?

Se o usuário **esqueceu a senha**, ele não pode fazer login. Por isso, esses endpoints precisam ser públicos, mas a segurança é garantida pelo token enviado por email.

### 2. Alguém pode abusar desses endpoints?

Não facilmente. Para redefinir uma senha, é necessário:
- Ter acesso ao email da vítima (para obter o token)
- Usar o token em até 15 minutos
- O token só funciona uma vez

### 3. E se alguém ficar enviando solicitações?

Você pode implementar **rate limiting** (limitação de taxa) para prevenir abuso. Isso pode ser feito com Spring Security ou bibliotecas como Bucket4j.

### 4. Posso mudar o tempo de expiração?

Sim! No arquivo `application.properties`:

```properties
secure.token.validity.minutes=30
```

Altere para o tempo desejado (em minutos).

## 🚨 Troubleshooting

### Ainda recebo erro 403

1. **Verifique se salvou o arquivo** - Certifique-se de salvar `SecurityConfigurations.java`
2. **Recompile o projeto** - Execute `mvn clean install`
3. **Reinicie a aplicação** - Pare e inicie novamente
4. **Verifique os logs** - Procure por erros de compilação

### Erro de compilação

Se houver erro ao compilar, verifique:
- As vírgulas entre os `.requestMatchers()`
- Os parênteses estão fechados corretamente
- Não há linhas duplicadas

### Endpoint não encontrado (404)

Se receber 404 em vez de 403:
- Verifique se o controller `PasswordResetController.java` está no projeto
- Verifique se a aplicação iniciou sem erros
- Confirme a URL: `http://localhost:8080/auth/password-reset/request`

## 📞 Suporte

Se o problema persistir:

1. Verifique os logs da aplicação
2. Confirme que todos os arquivos novos foram criados
3. Teste com cURL antes de testar no navegador
4. Consulte a documentação completa em `IMPLEMENTACAO_REDEFINICAO_SENHA.md`

---

**Última atualização:** Novembro 2024  
**Status:** ✅ Solução testada e validada
