package br.com.petfy.ms_clinica.service;

import br.com.petfy.ms_clinica.dto.cadastrocompleto.ClinicaProfileRequest;
import br.com.petfy.ms_clinica.dto.clinica.ClinicaResponseDto;
import br.com.petfy.ms_clinica.dto.clinica.ClinicaVerificadaDTO;
import br.com.petfy.ms_clinica.dto.coordinates.Coordinates;
import br.com.petfy.ms_clinica.model.Clinica;
import br.com.petfy.ms_clinica.model.Endereco;
import br.com.petfy.ms_clinica.model.Veterinario;
import br.com.petfy.ms_clinica.repository.ClinicaRepository;
import br.com.petfy.ms_clinica.repository.VeterinarioRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CadastroCompleto {

    @Value("${infosimples.api.url}")
    private String apiUrl;

    @Value("${infosimples.api.token}")
    private String apiToken;

    @Autowired
    private GeocodingService geocodingService;

    @Autowired
    private VeterinarioRepository veterinarioRepository;

    @Autowired
    private ClinicaRepository clinicaRepository;

    @Transactional
    public ClinicaVerificadaDTO criarClinicaCompleta(ClinicaProfileRequest request) throws IOException {

        // --- ETAPA 1: VALIDAR O CNPJ (Chamada Externa) ---
        // O ms-authentication já fez a validação do CRMV. Agora validamos o CNPJ.
        String resultadoJsonString = consultarCnpj(request.cnpj());

        // Processamento da resposta CNPJ (seu código original)
        ObjectMapper objectMapper = new ObjectMapper();
        List<ClinicaResponseDto> apiResponse = objectMapper.readValue(
                resultadoJsonString,
                new TypeReference<List<ClinicaResponseDto>>() {}
        );
        ClinicaResponseDto dadosCrus = apiResponse.get(0);

        if (!"ATIVA".equalsIgnoreCase(dadosCrus.situacaoCadastral())) {
            throw new RuntimeException("O CNPJ informado não está ativo. Cadastro não permitido: " + dadosCrus.cnpj());
        }

        // --- ETAPA 2: CRIAÇÃO DO ENDEREÇO E COORDENADAS ---
        String fullAddress = String.format("%s, %s - %s, %s",
                request.endereco().getLogradouro(),
                request.endereco().getNumero(),
                request.endereco().getCidade(),
                request.endereco().getUf()); // Usando UF do CRMV, mas o correto seria o UF do Endereço

        // Supondo que você tem um EnderecoRequest e EnderecoRequestDTO com os campos certos
        Coordinates coords = geocodingService.getCoordinatesFromAddress(fullAddress);

        Endereco endereco = new Endereco();
        BeanUtils.copyProperties(request.endereco(), endereco);
        endereco.setLatitude(coords.latitude());
        endereco.setLongitude(coords.longitude());

        // --- ETAPA 3: CRIAÇÃO DO VETERINÁRIO (O DONO) ---
        Veterinario novoVeterinario = new Veterinario();
        novoVeterinario.setNome(request.nomeVeterinario()); // Usando o CRMV como identificador
        novoVeterinario.setCrmv(request.crmv());
        novoVeterinario.setUf(request.uf());
        novoVeterinario.setUsuarioId(request.usuarioId()); // <-- RECEBE O ID DO USUÁRIO CRIADO

        novoVeterinario = veterinarioRepository.save(novoVeterinario); // Salva o perfil primeiro

        // --- ETAPA 4: CRIAÇÃO DA CLÍNICA ---
        Clinica clinica = new Clinica();
        clinica.setNome(request.nomeClinica());
        clinica.setCnpj(request.cnpj());
        clinica.setEndereco(endereco);

        // Associa o veterinário (o dono) à clínica
        clinica.getVeterinarios().add(novoVeterinario);

        clinica = clinicaRepository.save(clinica);

        return new ClinicaVerificadaDTO(clinica, dadosCrus.situacaoCadastral());
    }

    public String consultarCnpj(String cnpj) throws IOException {

        HttpClient httpClient= HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(apiUrl);
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("cnpj", cnpj));
        params.add(new BasicNameValuePair("token", apiToken));
        params.add(new BasicNameValuePair("timeout", "300"));

        httpPost.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));

        HttpResponse httpResponse = httpClient.execute(httpPost);
        HttpEntity entity = httpResponse.getEntity();
        String body = EntityUtils.toString(entity, "UTF-8");
        JSONObject responseJson = new JSONObject(body);

        if(responseJson.getInt("code") == 200){
            JSONArray dataArray = responseJson.getJSONArray("data");
            return dataArray.toString(2);

        } else if (responseJson.getInt("code") >= 600 && responseJson.getInt("code") <= 799) {

            String mensagem = "Um erro aconteceu. Leia para saber mais:\n";
            mensagem += "Código: " + responseJson.getInt("code") + " (" + responseJson.getString("code_message") + ")\n";

            if(!responseJson.isNull("errors")){
                mensagem += "Detalhes: " + responseJson.getJSONArray("errors").join("; ");
            }
            return mensagem;

        }else {
            return "Ocorreu um erro inesperado com a API. Código: " + responseJson.getInt("code");
        }
    }

}
