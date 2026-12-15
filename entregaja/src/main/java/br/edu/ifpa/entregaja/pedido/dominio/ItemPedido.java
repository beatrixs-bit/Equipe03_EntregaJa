package br.edu.ifpa.entregaja.pedido.dominio;

import java.math.BigDecimal;

import jakarta.persistence.Embeddable;

/**
 * Guarda uma cópia do nome e do preco no momento da compra.
 * Se o lojista mudar o preco depois, o pedido antigo não muda.
 */
@Embeddable
public class ItemPedido {

    private Long produtoId;
    private String nomeProduto;
    private BigDecimal precoUnitario;
    private int quantidade;

    protected ItemPedido() {
        // exigido pelo JPA
    }

    public ItemPedido(Long produtoId, String nomeProduto, BigDecimal precoUnitario, int quantidade) {
        this.produtoId = produtoId;
        this.nomeProduto = nomeProduto;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
