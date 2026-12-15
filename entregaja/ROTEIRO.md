# EntregaJá — roteiro técnico do projeto

Disciplina: Desenvolvimento de Aplicações Multicamadas — IFPA, 2026.2, turma da tarde (C795TK)
Prof. Marcio Goes do Nascimento

Leiam este roteiro inteiro uma vez antes de começar. Depois sigam na ordem: cada parte depende da anterior.

## Resumo em uma página

Vocês receberam um sistema que **já funciona pela metade**. O catálogo e o fechamento de pedido estão prontos. Falta o resto, e é isso que a equipe vai fazer.

| O que | Onde está explicado | Vale | Quando |
|---|---|---|---|
| Rodar o sistema e entender o código | Partes 1 a 4 | nota contínua | hoje, 10/12, em sala |
| Missão 1 — cancelar pedido | Parte 5 (guiada, com o código) | E3 | começa hoje, em sala |
| Missão 2 — pagamento sem cobrança duplicada | Parte 6 | E3 | até 17/12 |
| Missão 3 — acompanhamento da entrega | Parte 7 | E3 | até 17/12 |
| Projeto Final — separar o pagamento em um serviço | Parte 8 | PF | 17/12 |
| Documentação e defesa | Partes 9 e 10 | PF | 17/12 |

Notas: **E3 vale 3,0** (1,0 por missão) e **PF vale 5,0**. Os outros 2,0 da N2 são da avaliação contínua.

Como saber se uma missão está pronta: cada missão tem testes automáticos já escritos. **A missão está cumprida quando os testes dela passam.**

---

## Parte 1 — Preparar a máquina

Precisa estar instalado:

- **JDK 17 ou mais novo** (17, 21 ou 25). Para conferir, abram o terminal e digitem `java -version`.
- **Git**. Para conferir: `git --version`.
- **Uma IDE**: IntelliJ IDEA Community, ou VS Code com o *Extension Pack for Java*.
- Um navegador.

**Não é preciso instalar o Maven.** O projeto traz o *Maven Wrapper* (os arquivos `mvnw` e `mvnw.cmd`), que baixa o Maven sozinho na primeira vez.

## Parte 2 — Rodar o sistema

1. Descompactem `entregaja.zip` em uma pasta de caminho curto, sem espaço e sem acento. Exemplo: `C:\projetos\entregaja`.
2. Abram o terminal **dentro dessa pasta** (a que tem o arquivo `pom.xml`) e executem:

   Windows:
   ```
   .\mvnw spring-boot:run
   ```
   Linux ou Mac:
   ```
   ./mvnw spring-boot:run
   ```

3. Na primeira vez ele baixa as dependências. Precisa de internet e leva alguns minutos. Está pronto quando aparecer `Started EntregaJaApplication`.
4. Abram http://localhost:8080 no navegador. Tem que aparecer o catálogo.
5. Em **outro** terminal, na mesma pasta, executem os testes:

   ```
   .\mvnw test
   ```

   O final tem que ser `BUILD SUCCESS`, com 13 testes ignorados (*skipped*). Esses 13 são os testes das missões, que começam desligados.

6. Criem o repositório da equipe **antes de mexer em qualquer arquivo**:

   ```
   git init
   git add .
   git commit -m "Versao inicial do EntregaJa"
   ```

   Depois criem o repositório no GitHub e enviem (`git remote add origin ...`, `git push -u origin main`).

Para parar o sistema: Ctrl+C no terminal em que ele está rodando.

O banco de dados fica na memória. Toda vez que o sistema reinicia, os pedidos somem e o estoque volta ao inicial. Podem testar à vontade.

Também dá para rodar pela IDE: abrir a pasta como projeto Maven e executar a classe `EntregaJaApplication`.

### Problemas mais comuns

| Mensagem ou sintoma | O que fazer |
|---|---|
| `release version 17 not supported` | O Java da máquina é antigo. Instalar o JDK 17 ou 21. |
| `JAVA_HOME is not set` ou `JAVA_HOME not found` | Definir a variável de ambiente `JAVA_HOME` com a pasta do JDK, ou rodar pela IDE. |
| `Port 8080 was already in use` | Outro programa está usando a porta. Fechar o programa, ou rodar com `.\mvnw spring-boot:run "-Dspring-boot.run.arguments=--server.port=8090"` e acessar pela porta 8090. |
| `Could not transfer artifact` | Problema de rede ao baixar as dependências. Tentar em outra rede, ou chamar o professor. |
| No PowerShell, `mvnw` não é reconhecido | Faltou o `.\` na frente: `.\mvnw`. |
| A alteração no código não apareceu | O sistema não recarrega sozinho. Parar com Ctrl+C e rodar de novo. |

Se aparecer outro erro, copiem a mensagem inteira do terminal para mostrar ao professor.

## Parte 3 — Conhecer o sistema pela tela

Com o sistema rodando em http://localhost:8080, façam na ordem e anotem o que acontece:

1. Busquem `tapioca` no catálogo. Filtrem pela categoria Bebidas.
2. Adicionem dois produtos ao carrinho e cliquem em **Fechar pedido** sem preencher nome nem endereço. Leiam a mensagem que aparece embaixo. Qual foi o código HTTP?
3. Preencham nome e endereço e fechem o pedido. Confiram que o **estoque diminuiu** no catálogo.
4. Tentem comprar a **Dipirona** (estoque 0). Qual foi o código HTTP?
5. Coloquem no carrinho 1 Arroz e 5 Vatapá (só existem 3). Fechem o pedido. Confiram o estoque do arroz: ele mudou?
6. Na lista de pedidos, cliquem em **Pagar (PIX)** e depois em **Cancelar**. Qual foi o código HTTP?

O que vocês devem ter visto:

| Passo | Código | Significado | Quem respondeu |
|---|---|---|---|
| 2 | 400 | os dados enviados estão incompletos | a validação do `NovoPedidoDTO`, antes de chegar ao serviço |
| 3 | 201 | pedido criado | `PedidoService.criar` |
| 4 e 5 | 422 | os dados estão completos, mas uma regra do negócio não deixa | `Produto.baixarEstoque`, na camada de domínio |
| 6 | 501 | o servidor ainda não sabe fazer isso | `PedidoService`, nas missões que são de vocês |

No passo 5 o estoque do arroz **não muda**, embora o arroz tivesse estoque. O pedido inteiro foi desfeito porque tudo acontece em uma única transação. Guardem esse exemplo: ele vai para a defesa.

Outros lugares para explorar:

- http://localhost:8080/swagger-ui.html — todas as rotas da API, com botão para testar.
- `docs/api.http` — as mesmas requisições, prontas para executar pela IDE.
- http://localhost:8080/h2-console — o banco de dados. Em *JDBC URL* coloquem `jdbc:h2:mem:entregaja`, usuário `sa`, senha em branco.

## Parte 4 — Entender o código

### 4.1 Mapa das pastas

Tudo fica em `src/main/java/br/edu/ifpa/entregaja`. O sistema é dividido primeiro por **módulo** (assunto do negócio) e, dentro de cada módulo, por **camada**.

```
entregaja
├── catalogo                  módulo: produtos, categorias e estoque
│   ├── web                   camada de apresentação  (CatalogoController)
│   ├── aplicacao             camada de serviço       (CatalogoService, CatalogoFachada, DTOs)
│   ├── dominio               camada de domínio       (Produto, Categoria)
│   └── persistencia          camada de persistência  (ProdutoRepository, CategoriaRepository)
├── pedido                    módulo: pedidos e entrega
│   ├── web                   (PedidoController)
│   ├── aplicacao             (PedidoService, DTOs)      <- as missões mexem aqui
│   ├── dominio               (Pedido, ItemPedido, StatusPedido)  <- e aqui
│   └── persistencia          (PedidoRepository)
├── pagamento                 módulo: contrato com a operadora (GatewayPagamento) e o simulador
└── compartilhado             exceções e o tradutor de erros para HTTP (TratadorDeErros)
```

A tela fica em `src/main/resources/static/index.html`. Ela só conversa com o servidor pela API REST.

### 4.2 O que cada camada pode e não pode fazer

| Camada | Responsabilidade | Não pode |
|---|---|---|
| **web** (apresentação) | receber a requisição HTTP, validar o formato, chamar o serviço, devolver a resposta | ter regra de negócio; acessar repositório |
| **aplicacao** (serviço) | coordenar o caso de uso, abrir a transação, converter entidade em DTO | saber de HTTP (não devolve `ResponseEntity`, não escolhe código de status) |
| **dominio** | as regras do negócio (`baixarEstoque`, e as que vocês vão escrever em `Pedido`) | chamar serviço, repositório ou qualquer coisa de fora |
| **persistencia** | ler e gravar no banco | ter regra de negócio |

A dependência só anda em um sentido: web → aplicacao → dominio, e aplicacao → persistencia.

### 4.3 Seguindo uma requisição de ponta a ponta

Abram os arquivos nesta ordem e acompanhem o fechamento de um pedido (`POST /api/pedidos`):

1. `static/index.html`, função `fecharPedido` — monta o JSON e chama a API.
2. `pedido/web/PedidoController.java`, método `criar` — recebe o JSON como `NovoPedidoDTO`. O `@Valid` dispara a validação.
3. `pedido/aplicacao/NovoPedidoDTO.java` — as anotações `@NotBlank`, `@NotEmpty`, `@Min`. Se falharem, a resposta é 400 e o serviço nem é chamado.
4. `pedido/aplicacao/PedidoService.java`, método `criar` — abre a transação (`@Transactional`), baixa o estoque de cada item e grava o pedido.
5. `catalogo/aplicacao/CatalogoFachada.java` — a interface pela qual o pedido fala com o catálogo.
6. `catalogo/aplicacao/CatalogoService.java`, método `baixarEstoque` — busca o produto e pede a ele que baixe o estoque.
7. `catalogo/dominio/Produto.java`, método `baixarEstoque` — **a regra**. Se não tem estoque, lança `RegraDeNegocioException`.
8. `compartilhado/TratadorDeErros.java` — transforma a exceção em resposta HTTP 422.
9. `pedido/persistencia/PedidoRepository.java` — o Spring Data gera o SQL.

### 4.4 Três decisões de arquitetura que já estão no código

Vocês vão precisar explicar estas três na defesa:

1. **Monólito modular** (`docs/adr/0001-monolito-modular.md`). Uma aplicação só, um banco só, mas dividida em módulos.
2. **Módulos só se falam por interface** (`docs/adr/0002-modulos-se-falam-por-interface.md`). O `PedidoService` não usa `ProdutoRepository`. Ele usa `CatalogoFachada` e `GatewayPagamento`. É isso que permite separar um serviço depois.
3. **Estoque e pedido na mesma transação.** Consistência forte: ou grava tudo, ou não grava nada. É o que vocês viram no passo 5 da Parte 3.

### 4.5 Os testes

Em `src/test/java/br/edu/ifpa/entregaja`:

- `ProdutoTest` — teste de unidade do domínio. Não sobe o Spring, roda em milissegundos.
- `PedidoApiTest` — sobe o sistema inteiro e chama a API de verdade. Mais lento.
- `MissoesTest` — os testes das missões, desligados com `@Disabled`.

---

## Parte 5 — Missão 1: cancelar pedido (guiada)

Esta primeira vamos fazer juntos. Sigam cada passo e **entendam** o que estão digitando, porque as missões 2 e 3 seguem o mesmo caminho, sem o código pronto.

**O que o sistema deve fazer**

- `POST /api/pedidos/{id}/cancelamento` cancela o pedido.
- Só pode cancelar pedido que está `AGUARDANDO_PAGAMENTO` ou `PAGO`. Depois que entrou em preparo, não pode mais.
- Ao cancelar, os itens **voltam para o estoque**.
- Cancelar duas vezes o mesmo pedido responde 422 (e não devolve o estoque de novo).
- Pedido que não existe responde 404.

**Passo 1 — a regra, na camada de domínio.** Abram `pedido/dominio/Pedido.java` e acrescentem este método, logo depois de `getTotal()`:

```java
public void cancelar() {
    if (status != StatusPedido.AGUARDANDO_PAGAMENTO && status != StatusPedido.PAGO) {
        throw new RegraDeNegocioException("Pedido " + status + " não pode mais ser cancelado.");
    }
    status = StatusPedido.CANCELADO;
}
```

Reparem: a regra "quando pode cancelar" fica no `Pedido`, e não no controller nem no serviço. Quem conhece o estado do pedido é o próprio pedido.

**Passo 2 — o caso de uso, na camada de serviço.** Abram `pedido/aplicacao/PedidoService.java`, encontrem o método `cancelar` e troquem a linha do `throw new NaoImplementadoException(...)` por:

```java
Pedido pedido = pedidoOuErro(id);
pedido.cancelar();
for (ItemPedido item : pedido.getItens()) {
    catalogo.reporEstoque(item.getProdutoId(), item.getQuantidade());
}
return PedidoDTO.de(pedido);
```

Acrescentem o import no alto do arquivo:

```java
import br.edu.ifpa.entregaja.pedido.dominio.ItemPedido;
```

Linha por linha:

- `pedidoOuErro(id)` busca o pedido ou lança a exceção que vira 404.
- `pedido.cancelar()` aplica a regra do Passo 1. Se não puder cancelar, a exceção interrompe tudo aqui e o estoque não é mexido.
- O `for` devolve cada item ao estoque, **pela fachada** do catálogo.
- Não tem `pedidos.save(pedido)`. Dentro de um método `@Transactional`, o JPA grava sozinho as mudanças feitas nas entidades que ele carregou.
- Se qualquer linha falhar, a transação desfaz tudo.

**Passo 3 — o controller.** Não precisa mexer. O método `cancelar` do `PedidoController` já existe e já chama o serviço.

**Passo 4 — ligar os testes.** Abram `MissoesTest.java` e apaguem as três linhas `@Disabled("Missão 1")`. Executem:

```
.\mvnw test
```

Tem que dar `BUILD SUCCESS`, agora com 10 testes ignorados em vez de 13.

**Passo 5 — conferir na tela.** Reiniciem o sistema, fechem um pedido, vejam o estoque diminuir, cancelem o pedido e vejam o estoque voltar.

**Passo 6 — commit.**

```
git add .
git commit -m "Missao 1: cancelamento de pedido com devolucao de estoque"
```

**Passo 7 — escrevam um teste de unidade para a regra.** Criem `PedidoTest.java` ao lado de `ProdutoTest.java`, usando-o como modelo, com dois testes: um pedido novo pode ser cancelado; um pedido já cancelado não pode ser cancelado de novo.

---

## Parte 6 — Missão 2: pagamento sem cobrança duplicada

**O problema.** O cliente clica em Pagar, a internet do celular oscila e o aplicativo reenvia a requisição. Sem cuidado, o cliente é cobrado duas vezes. A solução se chama **idempotência**: a mesma requisição, repetida, produz o mesmo resultado de uma vez só.

O cliente envia um cabeçalho `Idempotency-Key` com um identificador da tentativa de pagamento. Se o servidor já viu aquela chave para aquele pedido, devolve o resultado anterior **sem cobrar de novo**.

**O que o sistema deve fazer**

- `POST /api/pedidos/{id}/pagamento`, com o cabeçalho `Idempotency-Key` e o corpo `{"forma": "PIX"}`.
- Pagamento aprovado: o pedido passa para `PAGO` e guarda a forma de pagamento. Resposta 200.
- Mesma chave enviada de novo: resposta 200 com o pedido `PAGO`, e **o gateway não é chamado outra vez**.
- Pedido já pago, com uma chave diferente: 422.
- Forma recusada pelo gateway (qualquer uma que não seja PIX ou CARTAO): 422, e o pedido continua `AGUARDANDO_PAGAMENTO`.
- Requisição sem o cabeçalho: 400. (Isso o Spring já faz sozinho, por causa do `@RequestHeader` no controller.)

**Caminho, na mesma ordem da missão 1**

1. **Domínio.** Em `Pedido.java`, criem o método `registrarPagamento(String chave, String forma)`. Ele confere se o pedido está `AGUARDANDO_PAGAMENTO` (se não estiver, `RegraDeNegocioException`), guarda a chave em `chavePagamento`, guarda a forma em `formaPagamento` e muda o status para `PAGO`. Os dois atributos já existem na classe.

2. **Serviço.** Em `PedidoService.pagar`, troquem o `throw` por esta sequência (está em português; vocês escrevem em Java):

   ```
   buscar o pedido (pedidoOuErro)
   se a chave recebida é igual à chave guardada no pedido:
       devolver o pedido como está          <- requisição repetida, não cobra
   se o pedido não está AGUARDANDO_PAGAMENTO:
       lançar RegraDeNegocioException
   chamar gateway.cobrar(chave, pedido.getTotal(), dados.forma())
   se o resultado não foi aprovado:
       lançar RegraDeNegocioException com o motivo
   pedido.registrarPagamento(chave, forma em maiúsculas)
   devolver o pedido
   ```

   Dica: para comparar a chave, usem `chaveIdempotencia.equals(pedido.getChavePagamento())`. Nessa ordem funciona mesmo quando a chave do pedido ainda é `null`.

3. **Controller.** Não precisa mexer.

4. **Testes.** Apaguem as cinco linhas `@Disabled("Missão 2")` e rodem `.\mvnw test`.

5. **Tela.** Reiniciem, fechem um pedido e cliquem em **Pagar (PIX)**.

6. **Commit.**

**Para pensar (e levar para a defesa):** a verificação da chave vem **antes** da verificação do status. O que aconteceria se a ordem fosse a contrária?

---

## Parte 7 — Missão 3: acompanhamento da entrega

Depende da missão 2, porque o pedido precisa estar pago para entrar em preparo.

**O que o sistema deve fazer**

- `PATCH /api/pedidos/{id}/status`, com o corpo `{"status": "EM_PREPARO"}`.
- O pedido só anda um passo de cada vez, nesta ordem: `PAGO → EM_PREPARO → EM_ROTA → ENTREGUE`.
- Qualquer outra mudança responde 422: pular etapa, voltar etapa, mexer em pedido não pago, cancelado ou já entregue.
- Status que não existe (por exemplo `"VOANDO"`) responde 400. (O Spring já faz sozinho, porque o campo é do tipo `StatusPedido`.)
- Pedido em rota não pode ser cancelado. (Se a missão 1 está certa, isso já funciona.)

**Caminho**

1. **Domínio.** Em `Pedido.java`, criem `avancarPara(StatusPedido novo)`. Só existem três transições válidas:

   | Status atual | Único status seguinte permitido |
   |---|---|
   | `PAGO` | `EM_PREPARO` |
   | `EM_PREPARO` | `EM_ROTA` |
   | `EM_ROTA` | `ENTREGUE` |

   Se a combinação (atual, novo) não é uma dessas três, `RegraDeNegocioException`. Se é, `status = novo`.

2. **Serviço.** Em `PedidoService.mudarStatus`: buscar o pedido, chamar `pedido.avancarPara(novo)`, devolver o DTO. Três linhas.

3. **Testes.** Apaguem as cinco linhas `@Disabled("Missão 3")` e rodem `.\mvnw test`. Agora nenhum teste é ignorado.

4. **Tela.** Paguem um pedido e usem o botão **Avançar entrega** até `ENTREGUE`.

5. **Commit.**

Com isso o **E3 está completo**: as três missões, com todos os testes passando.

---

## Parte 8 — Projeto Final: separar o pagamento em um serviço

O sistema é um monólito. No Projeto Final a equipe mostra como ele evolui para uma **arquitetura baseada em serviços**, separando o módulo de pagamento.

Por que o pagamento: ele depende de uma operadora externa, que pode ficar lenta ou cair. Um requisito do EntregaJá é que **falha no pagamento não pode derrubar o catálogo**.

A equipe escolhe **um** dos dois caminhos. O caminho A vale a nota cheia nesse critério. O caminho B vale até 70% dele.

### Caminho A — implementar o serviço

**A1. Criar o segundo sistema.** Gerem em https://start.spring.io um projeto Maven, Java 17, com a dependência *Spring Web*. Nome: `pagamento-service`. Coloquem em uma pasta ao lado do `entregaja`, no mesmo repositório Git. Em `application.properties`:

```
server.port=8081
```

**A2. Escrever a rota de cobrança no serviço novo.**

```java
@RestController
public class CobrancaController {

    public record Pedido(BigDecimal valor, String forma) {}
    public record Resultado(boolean aprovado, String codigoAutorizacao, String motivo) {}

    // guarda o resultado de cada chave já atendida: a idempotência agora também mora aqui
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
```

**A3. No `entregaja`, criar o adaptador que chama o serviço.** Novo arquivo `pagamento/GatewayPagamentoHttp.java`:

```java
@Component
@Profile("servicos")
public class GatewayPagamentoHttp implements GatewayPagamento {

    private final RestClient http;

    public GatewayPagamentoHttp(@Value("${pagamento.url:http://localhost:8081}") String url) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000);   // não espera mais que 2 s para conectar
        fabrica.setReadTimeout(3000);      // nem mais que 3 s pela resposta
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
            return new ResultadoPagamento(false, null, "Serviço de pagamento indisponível. Tente novamente em instantes.");
        }
    }
}
```

**A4. Dizer ao Spring qual implementação usar.** Em `GatewayPagamentoSimulado.java`, acrescentem `@Profile("!servicos")` embaixo do `@Component`. Assim:

- rodando normalmente (e nos testes), vale o simulado, dentro do monólito;
- rodando com o perfil `servicos`, vale o adaptador HTTP.

**A5. Rodar os dois.** Um terminal em cada pasta:

```
pagamento-service>  .\mvnw spring-boot:run
entregaja>          .\mvnw spring-boot:run "-Dspring-boot.run.profiles=servicos"
```

**A6. A demonstração que vale a nota.** Com os dois rodando, paguem um pedido. Depois **derrubem o `pagamento-service`** (Ctrl+C) e mostrem que:

- o catálogo continua funcionando e novos pedidos continuam sendo fechados;
- a tentativa de pagamento responde 422 com a mensagem de serviço indisponível, em até 2 ou 3 segundos, em vez de travar;
- o pedido continua `AGUARDANDO_PAGAMENTO` e pode ser pago quando o serviço voltar.

Reparem no que **não** mudou: `PedidoService` continua igual. Só entrou uma nova implementação de `GatewayPagamento`. É para isso que serve a interface.

### Caminho B — projetar o serviço, sem implementar

A equipe entrega, em `docs/`:

1. Uma **ADR** (usem `docs/adr/0000-modelo.md`) com a decisão de extrair o pagamento: contexto, alternativas (manter no monólito; extrair o catálogo em vez do pagamento), e consequências com ganhos **e custos**.
2. Um **diagrama C4 de contêineres** do sistema depois da extração: navegador, `entregaja`, `pagamento-service`, banco de dados, operadora externa, com o protocolo em cada seta.
3. O **contrato da API** do serviço novo: rota, cabeçalhos, corpo da requisição, corpo da resposta, códigos de status.
4. A resposta escrita a duas perguntas: o que acontece com o pedido se o serviço de pagamento estiver fora do ar? Como evitar cobrança duplicada agora que há uma rede entre os dois?

---

## Parte 9 — O que entra na documentação

Tudo dentro do repositório, na pasta `docs/`. Pode ser em Markdown.

1. **`README.md` atualizado**: nomes da equipe, como rodar, o que foi implementado.
2. **Diagrama C4 de contêineres** do sistema final (draw.io, PlantUML ou Structurizr; exportem como imagem).
3. **Três ADRs da equipe**, no modelo `docs/adr/0000-modelo.md`. Sugestões:
   - separar (ou não) o pagamento em um serviço;
   - idempotência no pagamento: onde guardar a chave;
   - estoque e pedido na mesma transação, em vez de consistência eventual;
   - banco compartilhado ou um banco por serviço;
   - comunicação síncrona (REST) ou assíncrona (eventos) para o status da entrega.
4. **Matriz de rastreabilidade** com pelo menos quatro linhas, neste formato:

   | Requisito | Decisão | Onde está no código | Como se verifica |
   |---|---|---|---|
   | Não vender item sem estoque | Estoque e pedido na mesma transação | `PedidoService.criar`, `Produto.baixarEstoque` | teste `semEstoqueResponde422ENaoGravaNada` |
   | Não cobrar duas vezes | Chave de idempotência | (preencham) | (preencham) |
   | Falha no pagamento não derruba o catálogo | (preencham) | (preencham) | (preencham) |

## Parte 10 — A defesa, em 17/12

Dez minutos por equipe, mais cinco de perguntas. Todos os integrantes falam.

1. **Demonstração (4 min).** Sistema rodando: fechar pedido, pagar, avançar a entrega até entregue, cancelar outro pedido e mostrar o estoque voltando. No caminho A, derrubar o serviço de pagamento.
2. **Código (3 min).** Mostrar uma missão de ponta a ponta: controller, serviço, domínio. Rodar os testes.
3. **Decisões (3 min).** Explicar duas ADRs da equipe: o que foi decidido, o que se ganhou e o que se perdeu.

Perguntas que o professor pode fazer a qualquer integrante:

- Por que a regra de cancelamento está em `Pedido` e não no controller?
- Qual a diferença entre responder 400 e 422?
- O que é idempotência e por que o pagamento precisa dela?
- Por que o `PedidoService` não usa o `ProdutoRepository`?
- O que vocês ganharam e o que perderam ao separar o pagamento?
- Se o EntregaJá crescesse dez vezes, qual seria o próximo serviço a separar? Por quê?

## Parte 11 — Conferência antes de entregar

- [ ] `.\mvnw test` termina em `BUILD SUCCESS` com **zero** testes ignorados.
- [ ] As três missões funcionam pela tela.
- [ ] Nenhuma regra de negócio no controller.
- [ ] `PedidoService` continua sem usar `ProdutoRepository`.
- [ ] Repositório no GitHub com commits de **todos** os integrantes.
- [ ] `README.md` com os nomes da equipe.
- [ ] `docs/` com o diagrama C4, três ADRs e a matriz de rastreabilidade.
- [ ] Caminho A: a pasta `pagamento-service` está no repositório. Caminho B: ADR, diagrama, contrato e respostas estão em `docs/`.
- [ ] Link do repositório enviado ao professor pelo SIGAA **antes da aula de 17/12**.

## Como a nota é composta

| Item | Pontos |
|---|---|
| **E3** — Missão 1 (testes passando, regra no domínio) | 1,0 |
| **E3** — Missão 2 | 1,0 |
| **E3** — Missão 3 | 1,0 |
| **PF** — Serviço de pagamento (caminho A: até 2,0; caminho B: até 1,4) | 2,0 |
| **PF** — Documentação (C4, ADRs com ganhos e custos, rastreabilidade) | 1,5 |
| **PF** — Defesa (demonstração e respostas individuais) | 1,5 |
| **Contínua** — presença, trabalho em sala em 10/12, histórico de commits | 2,0 |
| **N2** | **10,0** |
