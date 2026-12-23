# Backend do E-commerce Nexo

API REST para uma plataforma de e-commerce, desenvolvida com **Java e Spring Boot**. O backend concentra as regras de negócio da loja: catálogo de produtos e categorias, usuários, criação de pedidos, reserva de estoque e integração de pagamentos.

O projeto foi construído com foco em organização por domínio, persistência relacional, segurança baseada em JWT e integração com serviços externos.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 25 | Linguagem e runtime do projeto |
| Spring Boot 4.2.1 | Configuração e execução da aplicação (Framework) |
| Neon | Banco de dados Postgres |
| Clerk | Identidade e autenticação dos usuários |
| Resend | Envio de e-mails automáticos ao finalizar o pagamento |

## Arquitetura

A aplicação é organizada por domínio, com separação entre camada de aplicação e infraestrutura.

```text
src/main/java/org/curso/ecommerce/projeto_nexo/
├── categoria/
│   ├── application/
│   │   ├── controller/
│   │   ├── dto/
│   │   └── service/
│   └── infrastructure/
│       ├── entity/
│       └── repository/
├── produto/
│   ├── application/
│   │   ├── controller/
│   │   ├── dto/
│   │   └── service/
│   └── infrastructure/
│       ├── entity/
│       └── repository/
├── usuario/
│   ├── application/
│   │   ├── controller/
│   │   ├── dto/
│   │   └── service/
│   └── infrastructure/
│       ├── entity/
│       └── repository/
├── pedido/
│   ├── application/
│   │   ├── controller/
│   │   ├── dto/
│   │   └── service/
│   └── infrastructure/
│       ├── entity/
│       └── repository/
├── pagamento/
│   ├── controller/
│   ├── dto/
│   └── service/
├── notificacao/
│   └── service/
└── config/
    ├── exception/
    ├── SecurityConfig.java
    └── StripeConfig.java
```

### Responsabilidades das camadas

- **Controller:** recebe requisições HTTP, extrai dados de autenticação e delega o processamento.
- **DTO:** define os dados aceitos e retornados pela API, evitando expor diretamente as entidades JPA.
- **Service:** concentra as regras de negócio e delimita operações transacionais.
- **Entity:** representa os dados persistidos e seus relacionamentos.
- **Repository:** abstrai consultas e operações de persistência por meio do Spring Data JPA.
- **Config:** centraliza segurança, integração externa e tratamento global de exceções.

## Modelo de domínio

O schema relacional inicial é composto por cinco tabelas:

```mermaid
erDiagram
    USUARIO ||--o{ PEDIDO : realiza
    CATEGORIA ||--o{ PRODUTO : organiza
    PEDIDO ||--|{ ITEM_PEDIDO : contem
    PRODUTO ||--o{ ITEM_PEDIDO : compoe

    USUARIO {
        bigint id PK
        varchar clerk_id UK
        varchar nome
        varchar email UK
        varchar role
        timestamptz created_at
    }
    CATEGORIA {
        bigint id PK
        varchar nome
        varchar slug UK
    }
    PRODUTO {
        bigint id PK
        varchar nome
        text descricao
        integer preco
        integer estoque
        varchar imagem
        boolean ativo
        varchar slug UK
        bigint categoria_id FK
    }
    PEDIDO {
        bigint id PK
        varchar status_pedido
        integer total_cents
        varchar stripe_session_id UK
        bigint usuario_id FK
        timestamptz created_at
    }
    ITEM_PEDIDO {
        bigint id PK
        integer quantidade
        integer preco_unit_cents
        bigint pedido_id FK
        bigint produto_id FK
    }
```

### Decisões de modelagem

- O preço é armazenado em centavos, evitando cálculos monetários com float.
- `item_pedido` armazena a quantidade e o preço unitário no momento da compra. Assim, o histórico do pedido não depende de uma futura alteração do preço do produto.
- O pedido pertence a um usuário; os itens associam o pedido aos produtos comprados.

## Fluxos principais

### 1. Consulta do catálogo

1. O cliente consulta categorias e produtos.
2. Os controllers delegam a consulta aos respectivos services.
3. Os services recuperam as entidades pelos repositories.
4. Os dados são convertidos em DTOs de resposta.

As consultas `GET /categorias` e `GET /produtos` são públicas.

### 2. Criação de pedido e reserva de estoque

1. O cliente autenticado envia os produtos e as quantidades desejadas.
2. O backend identifica o usuário a partir do `sub` do JWT validado.
3. O serviço consulta os produtos no banco e utiliza os preços persistidos.
4. O estoque é validado e reservado dentro de uma transação.
5. Cada item do pedido registra quantidade e preço unitário aplicado à compra.
6. O pedido é persistido com status inicial `PENDENTE`.

O controle transacional e os bloqueios pessimistas do PostgreSQL foram exercitados em testes de integração durante a validação do projeto, incluindo concorrência pela última unidade, rollback e prevenção de devolução duplicada no fluxo de reserva testado.

### 3. Checkout e confirmação de pagamento

1. O cliente solicita o checkout para um pedido próprio.
2. O backend verifica a propriedade do pedido e seu status.
3. O backend monta os itens do Stripe a partir dos dados persistidos no pedido.
4. Uma Checkout Session é criada e sua identificação é associada ao pedido.
5. O Stripe envia eventos ao endpoint de webhook.
6. O backend valida a assinatura do webhook e correlaciona a sessão recebida ao pedido.
7. Após o evento de confirmação tratado pela aplicação, o status do pedido é atualizado e uma notificação via e-mail é enviada.

### 4. Integração com Clerk

- A API atua como OAuth2 Resource Server e valida JWTs.
- O identificador `sub` do token é associado ao `clerk_id` do usuário local.
- As authorities são derivadas do papel (`role`) armazenado no banco.
- O webhook do Clerk utiliza os cabeçalhos Svix para verificar a autenticidade dos eventos recebidos.

## Segurança e autorização

A aplicação utiliza Spring Security com sessões stateless e validação JWT.

| Recurso | Acesso |
|---|---|
| `GET /categorias` | Público |
| `GET /produtos` | Público |
| `POST /categorias` | Papel `ADMIN` |
| `POST /produtos` | Papel `ADMIN` |
| Endpoints de usuários | Autenticado, conforme configuração da aplicação |
| Endpoints de pedidos | Autenticado; operações de pedido usam a identidade do JWT |
| `POST /pagamentos/checkout/{pedidoId}` | Autenticado; o serviço verifica a propriedade do pedido |
| `POST /pagamentos/webhook` | Público na camada HTTP; valida a assinatura Stripe |
| `POST /webhooks/clerk` | Público na camada HTTP; valida a assinatura Svix |
| Swagger / OpenAPI | Público |

A liberação HTTP de webhooks não significa que qualquer requisição seja confiável: a assinatura enviada pelo provedor é validada antes de processar o evento.

## Rotas dos controllers

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| `GET` | `/categorias` | Lista categorias | Público |
| `POST` | `/categorias` | Cadastra categoria | `ADMIN` |
| `GET` | `/produtos` | Lista produtos | Público |
| `POST` | `/produtos` | Cadastra produto | `ADMIN` |
| `POST` | `/usuarios` | Cadastra usuário | Autenticado |
| `GET` | `/usuarios` | Lista usuários | Autenticado |
| `POST` | `/pedidos` | Cria pedido | Autenticado |
| `GET` | `/pedidos` | Lista pedidos do usuário autenticado | Autenticado |
| `POST` | `/pagamentos/checkout/{pedidoId}` | Cria sessão de checkout | Autenticado e proprietário do pedido |
| `POST` | `/pagamentos/webhook` | Recebe eventos Stripe | Assinatura Stripe obrigatória |
| `POST` | `/webhooks/clerk` | Recebe eventos Clerk | Assinatura Svix obrigatória |

### Exemplo — criação de pedido

`POST /pedidos`

```json
{
  "itens": [
    {
      "produtoId": 1,
      "quantidade": 2
    },
    {
      "produtoId": 4,
      "quantidade": 1
    }
  ]
}
```

O preço não é enviado pelo cliente. O backend consulta o preço cadastrado no bando de dados para cada produto.

### Exemplo — iniciar checkout

`POST /pagamentos/checkout/123`

A resposta do checkout utiliza o DTO:

```json
{
  "sessionId": "cs_test_...",
  "checkoutUrl": "https://checkout.stripe.com/..."
}
```

## Banco de dados e migrations

O PostgreSQL é o banco relacional da aplicação. O Flyway gerencia a criação do schema.

A estrutura de referência documentada neste projeto é a migration:

```text
src/main/resources/db/migration/
└── V1__create_initial_tables.sql
```

A V1 cria as tabelas `usuario`, `categoria`, `produto`, `pedido` e `item_pedido`, incluindo suas chaves primárias, estrangeiras e restrições de unicidade.

O Hibernate está configurado para validar o mapeamento com o schema (`spring.jpa.hibernate.ddl-auto=validate`), em vez de atualizar automaticamente a estrutura do banco.

## Configuração e execução local

### Pré-requisitos

- JDK 25.
- PostgreSQL compatível com a aplicação.
- Git.
- Conta Clerk para autenticação.
- Conta Stripe para checkout e webhooks de teste.
- Conta Resend para envio de e-mails.

### 1. Clonar o repositório

```bash
git clone <URL_DO_REPOSITORIO>
cd projeto_nexo
```

### 2. Configurar variáveis de ambiente

Configure as variáveis no ambiente local.

```bash
export DB_URL="jdbc:postgresql://localhost:5432/nexo"
export CLERK_ISSUER_URI="https://<seu-dominio-clerk>"
export CLERK_WEBHOOK_SECRET="<seu-segredo-svix>"
export STRIPE_SECRET_KEY="<sua-chave-stripe-de-teste>"
export STRIPE_WEBHOOK_SECRET="<seu-segredo-do-webhook-stripe>"
export RESEND_API_KEY="<sua-chave-resend>"
export RESEND_FROM_EMAIL="Nexo <no-reply@seudominio.com>"
export APP_SECURITY_CORS_ALLOWED_ORIGINS="<origem-do-frontend>"
```

### 3. Executar a aplicação

```bash
./gradlew bootRun
```

### 4. Acessar a documentação da API

Com a aplicação em execução:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`


## Tratamento de erros

A aplicação centraliza o tratamento de exceções com `@RestControllerAdvice`, incluindo respostas para:

- Dados de entrada inválidos.
- Recursos não encontrados.
- Acesso negado.
- Erros inesperados.

Os DTOs utilizam Jakarta Bean Validation para declarar regras de entrada, como campos obrigatórios, e-mail válido e quantidades positivas de produtos.

---

## Status do projeto

O Nexo é um projeto em desenvolvimento, com foco em consolidar uma API de e-commerce e seus fluxos essenciais. A implementação foi exercitada com testes automatizados e PostgreSQL em ambiente efêmero. A publicação em produção depende da validação final da integração de pagamentos, configuração por ambiente, credenciais e procedimentos operacionais do banco.

---

## Autor

Desenvolvido como projeto de portfólio para aplicar conceitos de desenvolvimento backend com Java, Spring Boot, APIs REST, PostgreSQL, segurança, transações e serviços externos.
