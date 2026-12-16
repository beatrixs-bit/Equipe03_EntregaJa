package br.edu.ifpa.entregaja.pedido.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.ifpa.entregaja.compartilhado.RegraDeNegocioException;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * As regras do pedido ficam aqui, na camada de dominio, e não no controller nem
 * no serviço.
 * E nesta classe que entram as regras das missões 1, 2 e 3 (veja MISSOES.md).
 */
@Entity
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String clienteNome;
    private String enderecoEntrega;

    @Enumerated(EnumType.STRING)
    private StatusPedido status = StatusPedido.AGUARDANDO_PAGAMENTO;

    private LocalDateTime criadoEm = LocalDateTime.now();

    private String formaPagamento;

    /**
     * Chave enviada pelo cliente no pagamento. Serve para não cobrar duas vezes
     * (missão 2).
     */
    private String chavePagamento;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {
        // exigido pelo JPA
    }

    public Pedido(String clienteNome, String enderecoEntrega) {
        this.clienteNome = clienteNome;
        this.enderecoEntrega = enderecoEntrega;
    }

    public void adicionarItem(Long produtoId, String nomeProduto, BigDecimal precoUnitario, int quantidade) {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraDeNegocioException("Não é possível alterar os itens de um pedido " + status + ".");
        }
        itens.add(new ItemPedido(produtoId, nomeProduto, precoUnitario, quantidade));
    }

    public BigDecimal getTotal() {
        return itens.stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void registrarPagamento(String chave, String forma) {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraDeNegocioException("Pedido " + status + " não pode ser pago.");
        }
        this.chavePagamento = chave;
        this.formaPagamento = forma;
        this.status = StatusPedido.PAGO;
    }

    public void avancarPara(StatusPedido novo) {
        boolean transicaoValida = (status == StatusPedido.PAGO && novo == StatusPedido.EM_PREPARO)
                || (status == StatusPedido.EM_PREPARO && novo == StatusPedido.EM_ROTA)
                || (status == StatusPedido.EM_ROTA && novo == StatusPedido.ENTREGUE);

        if (!transicaoValida) {
            throw new RegraDeNegocioException(
                    "Não é permitido avançar de " + status + " para " + novo + ".");
        }

        status = novo;
    }

    public void cancelar() {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO && status != StatusPedido.PAGO) {
            throw new RegraDeNegocioException("Pedido " + status + " não pode mais ser cancelado.");
        }
        status = StatusPedido.CANCELADO;
    }

    public Long getId() {
        return id;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public String getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public String getChavePagamento() {
        return chavePagamento;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }
}