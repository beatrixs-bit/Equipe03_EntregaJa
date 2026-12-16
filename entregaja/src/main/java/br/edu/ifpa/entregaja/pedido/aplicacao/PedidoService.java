package br.edu.ifpa.entregaja.pedido.aplicacao;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpa.entregaja.catalogo.aplicacao.CatalogoFachada;
import br.edu.ifpa.entregaja.catalogo.aplicacao.ProdutoResumo;
import br.edu.ifpa.entregaja.compartilhado.NaoEncontradoException;
//import br.edu.ifpa.entregaja.compartilhado.NaoImplementadoException;
import br.edu.ifpa.entregaja.pagamento.GatewayPagamento;
import br.edu.ifpa.entregaja.pedido.dominio.Pedido;
import br.edu.ifpa.entregaja.pedido.dominio.StatusPedido;
import br.edu.ifpa.entregaja.pedido.persistencia.PedidoRepository;
import br.edu.ifpa.entregaja.pedido.dominio.ItemPedido;
import br.edu.ifpa.entregaja.compartilhado.RegraDeNegocioException;
import br.edu.ifpa.entregaja.pagamento.ResultadoPagamento;

/**
 * Camada de serviço (aplicacao): coordena o caso de uso e abre a transação.
 * As regras em si ficam no dominio (Pedido, Produto).
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final CatalogoFachada catalogo;
    private final GatewayPagamento gateway;

    public PedidoService(PedidoRepository pedidos, CatalogoFachada catalogo, GatewayPagamento gateway) {
        this.pedidos = pedidos;
        this.catalogo = catalogo;
        this.gateway = gateway;
    }

    /**
     * Fecha o pedido e baixa o estoque na MESMA transação.
     * Se faltar estoque de qualquer item, nada e gravado (consistencia entre
     * estoque e pedido).
     */
    @Transactional
    public PedidoDTO criar(NovoPedidoDTO dados) {
        Pedido pedido = new Pedido(dados.clienteNome(), dados.enderecoEntrega());
        for (NovoPedidoDTO.Item item : dados.itens()) {
            ProdutoResumo produto = catalogo.baixarEstoque(item.produtoId(), item.quantidade());
            pedido.adicionarItem(produto.id(), produto.nome(), produto.preco(), item.quantidade());
        }
        return PedidoDTO.de(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoDTO> listar() {
        return pedidos.findAllByOrderByIdDesc().stream().map(PedidoDTO::de).toList();
    }

    @Transactional(readOnly = true)
    public PedidoDTO buscar(Long id) {
        return PedidoDTO.de(pedidoOuErro(id));
    }

    /** MISSÃO 1 - cancelar o pedido e devolver os itens ao estoque. */
    @Transactional
    public PedidoDTO cancelar(Long id) {
        Pedido pedido = pedidoOuErro(id);
        pedido.cancelar();
        for (ItemPedido item : pedido.getItens()) {
            catalogo.reporEstoque(item.getProdutoId(), item.getQuantidade());
        }
        return PedidoDTO.de(pedido);

    }

    /**
     * MISSÃO 2 - pagar o pedido pelo gateway, sem cobrar duas vezes a mesma
     * requisição.
     */
    @Transactional
    public PedidoDTO pagar(Long id, String chaveIdempotencia, PagamentoDTO dados) {
        Pedido pedido = pedidoOuErro(id);

        if (chaveIdempotencia.equals(pedido.getChavePagamento())) {
            return PedidoDTO.de(pedido);
        }

        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraDeNegocioException("Pedido não está aguardando pagamento.");
        }

        ResultadoPagamento resultado = gateway.cobrar(chaveIdempotencia, pedido.getTotal(), dados.forma());
        if (!resultado.aprovado()) {
            throw new RegraDeNegocioException(resultado.motivo());
        }

        pedido.registrarPagamento(chaveIdempotencia, dados.forma().toUpperCase());
        return PedidoDTO.de(pedido);
    }

    /** MISSÃO 3 - avancar o status da entrega, respeitando a ordem. */

    @Transactional
    public PedidoDTO mudarStatus(Long id, StatusPedido novo) {
        Pedido pedido = pedidoOuErro(id);
        //pedido.avancarPara(novo);
        return PedidoDTO.de(pedido);
    }

    private Pedido pedidoOuErro(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Pedido " + id + " não existe."));
    }
}