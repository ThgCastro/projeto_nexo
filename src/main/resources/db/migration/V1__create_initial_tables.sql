CREATE TABLE usuario (
                         id BIGSERIAL PRIMARY KEY,
                         clerk_id VARCHAR(255) UNIQUE,
                         nome VARCHAR(100) NOT NULL,
                         email VARCHAR(100) NOT NULL UNIQUE,
                         role VARCHAR(255) NOT NULL,
                         created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE categoria (
                           id BIGSERIAL PRIMARY KEY,
                           nome VARCHAR(255),
                           slug VARCHAR(255) UNIQUE
);

CREATE TABLE produto (
                         id BIGSERIAL PRIMARY KEY,
                         nome VARCHAR(255) NOT NULL,
                         descricao TEXT,
                         preco INTEGER NOT NULL,
                         estoque INTEGER NOT NULL,
                         imagem VARCHAR(255),
                         created_at TIMESTAMPTZ NOT NULL,
                         ativo BOOLEAN NOT NULL,
                         slug VARCHAR(255) UNIQUE,
                         categoria_id BIGINT NOT NULL,
                         CONSTRAINT fk_produto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);

CREATE TABLE pedido (
                        id BIGSERIAL PRIMARY KEY,
                        status_pedido VARCHAR(255) NOT NULL,
                        total_cents INTEGER NOT NULL,
                        stripe_session_id VARCHAR(255) NOT NULL UNIQUE,
                        created_at TIMESTAMPTZ NOT NULL,
                        usuario_id BIGINT NOT NULL,
                        CONSTRAINT fk_pedido_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

CREATE TABLE item_pedido (
                             id BIGSERIAL PRIMARY KEY,
                             quantidade INTEGER NOT NULL,
                             preco_unit_cents INTEGER NOT NULL,
                             pedido_id BIGINT NOT NULL,
                             produto_id BIGINT NOT NULL,
                             CONSTRAINT fk_item_pedido_pedido FOREIGN KEY (pedido_id) REFERENCES pedido (id),
                             CONSTRAINT fk_item_pedido_produto FOREIGN KEY (produto_id) REFERENCES produto (id)
);
