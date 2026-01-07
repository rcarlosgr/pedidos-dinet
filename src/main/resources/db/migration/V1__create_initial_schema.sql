CREATE TABLE clientes (
    id VARCHAR(50) PRIMARY KEY,
    activo BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE zonas (
    id VARCHAR(50) PRIMARY KEY,
    soporte_refrigeracion BOOLEAN NOT NULL DEFAULT false
);

CREATE TABLE pedidos (
    id UUID PRIMARY KEY,
    numero_pedido VARCHAR(100) NOT NULL,
    cliente_id VARCHAR(50) NOT NULL,
    zona_id VARCHAR(50) NOT NULL,
    fecha_entrega DATE NOT NULL,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('PENDIENTE', 'CONFIRMADO', 'ENTREGADO')),
    requiere_refrigeracion BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_numero_pedido UNIQUE (numero_pedido)
);

CREATE INDEX idx_pedidos_estado_fecha ON pedidos (estado, fecha_entrega);

CREATE TABLE cargas_idempotencia (
    id UUID PRIMARY KEY,
    idempotency_key VARCHAR(255) NOT NULL,
    archivo_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_idempotency_key_hash UNIQUE (idempotency_key, archivo_hash)
);

INSERT INTO clientes (id, activo) VALUES
    ('CLI-123', true),
    ('CLI-456', true),
    ('CLI-789', true),
    ('CLI-999', true),
    ('CLI-001', false);

INSERT INTO zonas (id, soporte_refrigeracion) VALUES
    ('ZONA1', true),
    ('ZONA2', true),
    ('ZONA3', false),
    ('ZONA4', false),
    ('ZONA5', true);

