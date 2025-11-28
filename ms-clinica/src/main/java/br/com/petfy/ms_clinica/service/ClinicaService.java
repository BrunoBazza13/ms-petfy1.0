package br.com.petfy.ms_clinica.service;
import br.com.petfy.ms_clinica.dto.agenda.AgendaDetalhadaDto;
import br.com.petfy.ms_clinica.dto.clinica.*;
import br.com.petfy.ms_clinica.dto.coordinates.Coordinates;
import br.com.petfy.ms_clinica.dto.distance.Distance;
import br.com.petfy.ms_clinica.dto.distance.DistanceMatrixResponse;
import br.com.petfy.ms_clinica.dto.distance.Element;
import br.com.petfy.ms_clinica.dto.veterinatiodto.VeterinarioResponseDTO;
import br.com.petfy.ms_clinica.model.Agenda;
import br.com.petfy.ms_clinica.model.Clinica;
import br.com.petfy.ms_clinica.model.Endereco;
import br.com.petfy.ms_clinica.model.Veterinario;
import br.com.petfy.ms_clinica.repository.ClinicaRepository;
import br.com.petfy.ms_clinica.repository.VeterinarioRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.apache.http.impl.client.HttpClients;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.json.JSONObject;


@Service
public class ClinicaService {

    @Value("${infosimples.api.url}")
    private String apiUrl;

    @Value("${infosimples.api.token}")
    private String apiToken;

    @Autowired
    private GeocodingService geocodingService;

    @Autowired
    private ClinicaRepository clinicaRepository;

    @Autowired
    private DistanceMatrix distanceMatrix;

    @Autowired
    private VeterinarioRepository veterinarioRepository;

    //criar um ms-para esta função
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


    public ClinicaVerificadaDTO cadastrarClinica(ClinicaResquestDTO resquestDTO, UUID usuarioId) throws IOException {

        Veterinario veterinario = veterinarioRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Perfil de Veterinário não encontrado para o usuário: " + usuarioId));

        String resultadoJsonString = consultarCnpj(resquestDTO.cnpj());

        ObjectMapper objectMapper = new ObjectMapper();

        List<ClinicaResponseDto> apiResponse = objectMapper.readValue(
                resultadoJsonString,
                new TypeReference<List<ClinicaResponseDto>>() {}
        );

        ClinicaResponseDto dadosCrus = apiResponse.get(0);

        if (!"ATIVA".equalsIgnoreCase(dadosCrus.situacaoCadastral())) {
            throw new RuntimeException("O CNPJ informado não está ativo. Cadastro não permitido: " + dadosCrus.cnpj());
        }

        Clinica clinica = new Clinica();
        clinica.setNome(resquestDTO.nome());
        clinica.setCnpj(resquestDTO.cnpj());
        clinica.getVeterinarios().add(veterinario);

        String fullAddress = String.format("%s, %s - %s, %s",
                resquestDTO.endereco().getLogradouro(),
                resquestDTO.endereco().getNumero(),
                resquestDTO.endereco().getCidade(),
                resquestDTO.endereco().getUf());

        Coordinates coords = geocodingService.getCoordinatesFromAddress(fullAddress);

        Endereco endereco = new Endereco();
        BeanUtils.copyProperties(resquestDTO.endereco(), endereco);
        endereco.setLatitude(coords.latitude());
        endereco.setLongitude(coords.longitude());
        clinica.setEndereco(endereco);

        clinica = clinicaRepository.save(clinica);

        return new ClinicaVerificadaDTO(clinica, dadosCrus.situacaoCadastral());

    }

    public List<ClinicaProximaDTO> findNearbyRealDistance(double userLat, double userLon) {

        List<Clinica> todasClinicas = clinicaRepository.findAll();

        if (todasClinicas.isEmpty()) {
            return new ArrayList<>();
        }

        String originCoords = userLat + "," + userLon;
        DistanceMatrixResponse response = distanceMatrix.getDistanceMatrix(originCoords, todasClinicas);

        List<ClinicaProximaDTO> clinicasComDistancia = new ArrayList<>();


        if (response != null && "OK".equals(response.status()) && !response.rows().isEmpty()) {

            List<Element> elements = response.rows().get(0).elements();

            for (int i = 0; i < todasClinicas.size(); i++) {

                if (i < elements.size() && "OK".equals(elements.get(i).status())) {

                    Clinica clinica = todasClinicas.get(i);
                    Distance distance = elements.get(i).distance();

                    List<VeterinarioResponseDTO> veterinariosDto = clinica.getVeterinarios().stream()
                            .map(VeterinarioResponseDTO::new) // Usa o construtor do DTO
                            .toList();

                    clinicasComDistancia.add(
                            new ClinicaProximaDTO(
                                    clinica.getId(),
                                    clinica.getNome(),
                                    clinica.getEndereco(),
                                    veterinariosDto,
                                    distance.text()
                            )
                    );
                }
            }
        }
        return clinicasComDistancia;
    }


    public ClinicaNomeDto bucarClinicaPorId(UUID id){

        Clinica clinica = clinicaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Clínica não encontrada com o ID: " + id));

        // 2. Converte a entidade para o DTO de resposta e o retorna.
        return new ClinicaNomeDto(clinica.getId(), clinica.getNome());

    }

    public List<ClinicaNomeDto> listarClinicas(List<UUID> ids) {
        List<Clinica> clinicas = clinicaRepository.findAllById(ids);
        return clinicas.stream()
                .map(ClinicaNomeDto::new)
                .toList();
    }

    public List<ClinicaVerificadaDTO> buscarClinicaDoVeterinarioLogado(UUID usuarioId) {

        Veterinario veterinario = veterinarioRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Veterinário não encontrado para este usuário."));

        // 2. Pega a Clínica vinculada a ele
        Set<Clinica> clinicas = veterinario.getClinicas();

        if (clinicas.isEmpty()) {
            throw new RuntimeException("Este veterinário não está vinculado a nenhuma clínica.");
        }

        // Transforma a lista de Entidades em lista de DTOs
        return clinicas.stream()
                .map(clinica -> new ClinicaVerificadaDTO(clinica, "Situação Cadastral: Ativa"))
                .collect(Collectors.toList());
    }


}
