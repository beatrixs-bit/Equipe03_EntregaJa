package br.edu.ifpa.entregaja.pedido.aplicacao;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** Corpo do POST /api/pedidos. As anotacoes fazem a validação de formato (HTTP 400). */
public record NovoPedidoDTO(
        @NotBlank(message = "Informe o nome do cliente.") String clienteNome,
        @NotBlank(message = "Informe o endereço de entrega.") String enderecoEntrega,
        @NotEmpty(message = "O pedido precisa de pelo menos um item.") @Valid List<Item> itens) {

    public record Item(
            @NotNull(message = "Informe o produto.") Long produtoId,
            @Min(value = 1, message = "A quantidade mínima é 1.") int quantidade) {
    }
}
