package br.edu.ifpa.entregaja.catalogo.dominio;

import java.math.BigDecimal;

import br.edu.ifpa.entregaja.compartilhado.RegraDeNegocioException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;

@Entity
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String descricao;
    private BigDecimal preco;
    private int estoque;
    private boolean ativo = true;

    @ManyToOne(optional = false)
    private Categoria categoria;

    /** Trava otimista: se dois pedidos tentarem baixar o mesmo estoque ao mesmo tempo, um deles falha. */
    @Version
    private long versao;

    protected Produto() {
        // exigido pelo JPA
    }

    public Produto(String nome, String descricao, BigDecimal preco, int estoque, Categoria categoria) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.estoque = estoque;
        this.categoria = categoria;
    }

    /** Regra do dominio: não se vende o que não tem em estoque. */
    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new RegraDeNegocioException("A quantidade deve ser maior que zero.");
        }
        if (quantidade > estoque) {
            throw new RegraDeNegocioException(
                    "Estoque insuficiente para " + nome + ": pedido " + quantidade + ", disponível " + estoque + ".");
        }
        estoque -= quantidade;
    }

    public void reporEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new RegraDeNegocioException("A quantidade deve ser maior que zero.");
        }
        estoque += quantidade;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public int getEstoque() {
        return estoque;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
