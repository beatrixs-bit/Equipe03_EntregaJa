package br.edu.ifpa.entregaja;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Funções de apoio para os testes que chamam a API de verdade (sobem o Spring e o banco em memória). */
@SpringBootTest
@AutoConfigureMockMvc
abstract class ApiBaseTest {

    @Autowired
    protected MockMvc api;

    @Autowired
    protected ObjectMapper json;

    /** Procura no catalogo e devolve o primeiro produto cujo nome contem o texto. */
    protected JsonNode produto(String parteDoNome) throws Exception {
        String corpo = api.perform(get("/api/produtos").param("busca", parteDoNome))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(corpo).get(0);
    }

    protected int estoqueDe(String parteDoNome) throws Exception {
        return produto(parteDoNome).get("estoque").asInt();
    }

    protected String corpoDoPedido(long produtoId, int quantidade) {
        return """
                {"clienteNome": "Maria Souza", "enderecoEntrega": "Tv. Mauriti, 100 - Pedreira",
                 "itens": [{"produtoId": %d, "quantidade": %d}]}
                """.formatted(produtoId, quantidade);
    }

    /** Cria um pedido com um único produto e devolve o id do pedido. */
    protected long criarPedido(String parteDoNome, int quantidade) throws Exception {
        long produtoId = produto(parteDoNome).get("id").asLong();
        String corpo = api.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON)
                .content(corpoDoPedido(produtoId, quantidade)))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(corpo).get("id").asLong();
    }
}
