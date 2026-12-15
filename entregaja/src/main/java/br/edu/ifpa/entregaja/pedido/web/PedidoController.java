package br.edu.ifpa.entregaja.pedido.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpa.entregaja.pedido.aplicacao.MudancaStatusDTO;
import br.edu.ifpa.entregaja.pedido.aplicacao.NovoPedidoDTO;
import br.edu.ifpa.entregaja.pedido.aplicacao.PagamentoDTO;
import br.edu.ifpa.entregaja.pedido.aplicacao.PedidoDTO;
import br.edu.ifpa.entregaja.pedido.aplicacao.PedidoService;
import jakarta.validation.Valid;

/**
 * Camada de apresentacao dos pedidos.
 * Os três últimos métodos já estão mapeados, mas o serviço ainda responde 501:
 * são as missões 1, 2 e 3. Não e preciso alterar este controller para cumpri-las.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidos;

    public PedidoController(PedidoService pedidos) {
        this.pedidos = pedidos;
    }

    @PostMapping
    public ResponseEntity<PedidoDTO> criar(@Valid @RequestBody NovoPedidoDTO dados) {
        PedidoDTO criado = pedidos.criar(dados);
        return ResponseEntity.created(URI.create("/api/pedidos/" + criado.id())).body(criado);
    }

    @GetMapping
    public List<PedidoDTO> listar() {
        return pedidos.listar();
    }

    @GetMapping("/{id}")
    public PedidoDTO buscar(@PathVariable Long id) {
        return pedidos.buscar(id);
    }

    /** Missão 1 */
    @PostMapping("/{id}/cancelamento")
    public PedidoDTO cancelar(@PathVariable Long id) {
        return pedidos.cancelar(id);
    }

    /** Missão 2 - o cabeçalho Idempotency-Key identifica a tentativa de pagamento. */
    @PostMapping("/{id}/pagamento")
    public PedidoDTO pagar(@PathVariable Long id,
            @RequestHeader("Idempotency-Key") String chaveIdempotencia,
            @Valid @RequestBody PagamentoDTO dados) {
        return pedidos.pagar(id, chaveIdempotencia, dados);
    }

    /** Missão 3 */
    @PatchMapping("/{id}/status")
    public PedidoDTO mudarStatus(@PathVariable Long id, @Valid @RequestBody MudancaStatusDTO dados) {
        return pedidos.mudarStatus(id, dados.status());
    }
}
