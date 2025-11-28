package br.com.petfy.ms_authentication.mailing;

import br.com.petfy.ms_authentication.model.Usuario;
import org.springframework.web.util.UriComponentsBuilder;

public class PasswordResetEmailContext extends AbstractEmailContext {

    private String token;

    @Override
    public <T> void init(T context) {
        Usuario usuario = (Usuario) context;
        put("firstName", usuario.getLogin().split("@")[0]); // Extrai o nome do email
        setTemplateLocation("mailing/password-reset");
        setSubject("Redefinição de Senha - Petfy");
        setFrom("no-reply@petfy.com.br");
        setTo(usuario.getLogin());
    }

    public void setToken(String token) {
        this.token = token;
        put("token", token);
    }

    public void buildResetUrl(final String baseURL, final String token) {
        final String url = UriComponentsBuilder.fromHttpUrl(baseURL)
                .path("/auth/password-reset/confirm")
                .queryParam("token", token)
                .toUriString();
        put("resetUrl", url);
    }
}
