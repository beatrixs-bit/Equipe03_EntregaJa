package br.edu.ifpa.entregaja.pagamento;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@Profile("servicos")
public class GatewayPagamentoHttp implements GatewayPagamento {

    private final RestClient http;

    public GatewayPagamentoHttp(@Value("${pagamento.url:http://localhost:8081}") String url) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000); // não espera mais que 2 s para conectar
        fabrica.setReadTimeout(3000); // nem mais que 3 s pela resposta
        this.http = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    @Override
    public ResultadoPagamento cobrar(String chaveIdempotencia, BigDecimal valor, String forma) {
        try {
            return http.post().uri("/cobrancas")
                    .header("Idempotency-Key", chaveIdempotencia)
                    .body(Map.of("valor", valor, "forma", forma))
                    .retrieve()
                    .body(ResultadoPagamento.class);
        } catch (RestClientException e) {
            return new ResultadoPagamento(false, null,
                    "Serviço de pagamento indisponível. Tente novamente em instantes.");
        }
    }
}