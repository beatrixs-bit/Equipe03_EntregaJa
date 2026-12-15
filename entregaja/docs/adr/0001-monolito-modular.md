# ADR 0001 — Começar como monólito modular

**Situação:** aceita
**Data:** 10/12/2026

## Contexto

O EntregaJá é um marketplace de bairro que está saindo das vendas por aplicativo de mensagens. O volume inicial é pequeno, mas há picos em promoções, e o catálogo é a parte mais acessada. A equipe é pequena e não tem experiência em operar vários serviços.

## Decisão

Uma única aplicação Spring Boot, um único banco, dividida em módulos por assunto do negócio (`catalogo`, `pedido`, `pagamento`). Cada módulo tem as suas camadas (`web`, `aplicacao`, `dominio`, `persistencia`).

## Alternativas consideradas

- **Microsserviços desde o início.** Daria escalabilidade independente para o catálogo, mas exige rede entre os serviços, um banco por serviço, monitoramento e implantação separados. É custo alto para um sistema que ainda não tem a carga que justifique.
- **Monólito sem divisão em módulos** (pacotes `controller`, `service`, `repository` para tudo). É mais simples no começo, mas tudo fica acoplado a tudo, e extrair um serviço depois vira reescrita.

## Consequências

- **Ganho:** fechar o pedido e baixar o estoque acontecem na mesma transação. Não há risco de vender sem estoque por falha de rede entre serviços.
- **Ganho:** um só processo para rodar, testar e implantar.
- **Custo:** não dá para escalar só o catálogo. Em um pico de promoção, é a aplicação inteira que precisa de mais máquinas.
- **Custo:** uma falha grave em um módulo derruba todos.
- **Como reduzimos o custo:** os módulos só se falam por interfaces (ver ADR 0002), o que deixa o caminho aberto para extrair um serviço quando valer a pena.
