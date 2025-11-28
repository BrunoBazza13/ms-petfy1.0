package br.com.petfy.ms_authentication.mailing;

import br.com.petfy.ms_authentication.model.Usuario;
import org.springframework.web.util.UriComponentsBuilder;

public class AccountVerificationEmailContext extends AbstractEmailContext{

    private String token;

    @Override
    public <T> void init(T context) {
        Usuario user = (Usuario) context;
        put("firstName", user.getLogin()); // ou primeiro nome se tiver
        setTemplateLocation("mailing/email-verification");
        setSubject("Complete your registration");
        setFrom("no-reply@seuservidor.com");
        setTo(user.getLogin());
    }

    public void setToken(String token) {
        this.token = token;
        put("token", token);
    }

    public void buildVerificationUrl(final String baseURL, final String token) {
        final String url = UriComponentsBuilder.fromHttpUrl(baseURL)
                .path("/auth/register/verify")
                .queryParam("token", token)
                .toUriString();
        put("verificationURL", url);
    }

}
