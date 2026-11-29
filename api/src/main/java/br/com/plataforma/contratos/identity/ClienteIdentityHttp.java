package br.com.plataforma.contratos.identity;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Chama o identity direto, pelo nome do serviço na rede interna (Contrato §9.1). O endereço vem de
 * IDENTITY_BASE_URL; o padrão é o nome do container do compose. Timeout de 1,5 segundo, porque o
 * nome do responsável é opcional e a listagem não pode esperar o identity além disso.
 */
@Component
public class ClienteIdentityHttp implements ClienteIdentity {

    private static final Logger log = LoggerFactory.getLogger(ClienteIdentityHttp.class);
    private static final int TAMANHO_MAXIMO_DO_NOME = 255;

    private final String baseUrl;
    private final Duration timeout;
    private final HttpClient http;
    private final ObjectMapper mapper;

    public ClienteIdentityHttp(@Value("${IDENTITY_BASE_URL:http://identity:8081}") String baseUrl,
                               @Value("${identity.timeout-ms:1500}") long timeoutMs,
                               ObjectMapper mapper) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.timeout = Duration.ofMillis(timeoutMs);
        this.http = HttpClient.newBuilder().connectTimeout(timeout).build();
        this.mapper = mapper;
    }

    @Override
    public Optional<String> nomeDoUsuario(UUID usuarioId, String tokenDoUsuario) {
        try {
            HttpRequest pedido = HttpRequest.newBuilder(URI.create(baseUrl + "/api/identity/usuarios/" + usuarioId))
                    .timeout(timeout)
                    .header("Authorization", "Bearer " + tokenDoUsuario)
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> resposta = http.send(pedido, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() != 200) {
                log.warn("Identity respondeu {} ao buscar o usuário {}; o contrato fica sem responsavelNome.",
                        resposta.statusCode(), usuarioId);
                return Optional.empty();
            }
            String nome = mapper.readTree(resposta.body()).path("data").path("nome").asText("").strip();
            if (nome.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(nome.length() > TAMANHO_MAXIMO_DO_NOME ? nome.substring(0, TAMANHO_MAXIMO_DO_NOME) : nome);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Consulta ao identity interrompida para o usuário {}.", usuarioId);
            return Optional.empty();
        } catch (Exception e) {
            // Sem o token no log, só o tipo do erro.
            log.warn("Identity indisponível ao buscar o usuário {}: {}", usuarioId, e.toString());
            return Optional.empty();
        }
    }
}
