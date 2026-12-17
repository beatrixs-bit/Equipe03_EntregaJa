package br.edu.ifpa.pagamento;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CobrancaController {

	public record Pedido(BigDecimal valor, String forma) {
	}

	public record Resultado(boolean aprovado, String codigoAutorizacao, String motivo) {
	}

	// guarda o resultado de cada chave já atendida: a idempotência agora também
	// mora aqui
	private final Map<String, Resultado> atendidas = new ConcurrentHashMap<>();

	@PostMapping("/cobrancas")
	public Resultado cobrar(@RequestHeader("Idempotency-Key") String chave, @RequestBody Pedido pedido) {
		return atendidas.computeIfAbsent(chave, c -> {
			boolean aceita = "PIX".equalsIgnoreCase(pedido.forma()) || "CARTAO".equalsIgnoreCase(pedido.forma());
			return aceita
					? new Resultado(true, UUID.randomUUID().toString().substring(0, 8), null)
					: new Resultado(false, null, "Forma de pagamento não aceita: " + pedido.forma());
		});
	}
}