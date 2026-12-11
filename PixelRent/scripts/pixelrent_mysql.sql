CREATE DATABASE IF NOT EXISTS pixelrent_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE pixelrent_db;

CREATE TABLE IF NOT EXISTS clientes (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    CONSTRAINT pk_clientes PRIMARY KEY (rut)
);

CREATE TABLE IF NOT EXISTS arriendos (
    codigo VARCHAR(7) NOT NULL,
    cliente_rut VARCHAR(12) NOT NULL,
    tipo_arriendo VARCHAR(10) NOT NULL,
    dias INT NOT NULL,
    estado VARCHAR(15) NOT NULL,
    costo_base DECIMAL(10, 2) NOT NULL,
    descuento DECIMAL(10, 2) NOT NULL,
    costo_final DECIMAL(10, 2) NOT NULL,
    CONSTRAINT pk_arriendos PRIMARY KEY (codigo),
    CONSTRAINT fk_arriendos_cliente FOREIGN KEY (cliente_rut)
        REFERENCES clientes (rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_arriendos_tipo CHECK (tipo_arriendo IN ('Consola', 'Juego')),
    CONSTRAINT chk_arriendos_dias CHECK (dias BETWEEN 1 AND 14),
    CONSTRAINT chk_arriendos_estado CHECK (estado IN ('Reservado', 'Entregado', 'Devuelto'))
);

CREATE TABLE IF NOT EXISTS arriendos_consola (
    codigo VARCHAR(7) NOT NULL,
    modelo VARCHAR(10) NOT NULL,
    cantidad_controles INT NOT NULL,
    CONSTRAINT pk_arriendos_consola PRIMARY KEY (codigo),
    CONSTRAINT fk_arriendos_consola_arriendo FOREIGN KEY (codigo)
        REFERENCES arriendos (codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_consola_modelo CHECK (modelo IN ('PS5', 'Xbox', 'Switch')),
    CONSTRAINT chk_consola_controles CHECK (cantidad_controles BETWEEN 1 AND 4)
);

CREATE TABLE IF NOT EXISTS arriendos_juego (
    codigo VARCHAR(7) NOT NULL,
    titulo VARCHAR(50) NOT NULL,
    categoria VARCHAR(15) NOT NULL,
    CONSTRAINT pk_arriendos_juego PRIMARY KEY (codigo),
    CONSTRAINT fk_arriendos_juego_arriendo FOREIGN KEY (codigo)
        REFERENCES arriendos (codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_juego_categoria CHECK (categoria IN ('Estreno', 'Clásico'))
);

INSERT IGNORE INTO clientes (rut, nombre_completo, telefono) VALUES
('15234890-4', 'Camila Soto Rojas', '981122334'),
('17845123-K', 'Diego Fuentes Parra', '974455667');

INSERT IGNORE INTO arriendos (codigo, cliente_rut, tipo_arriendo, dias, estado, costo_base, descuento, costo_final) VALUES
('AR-0001', '15234890-4', 'Consola', 3, 'Reservado', 16000.00, 0.00, 16000.00),
('AR-0002', '17845123-K', 'Juego', 2, 'Entregado', 4000.00, 0.00, 4000.00);

INSERT IGNORE INTO arriendos_consola (codigo, modelo, cantidad_controles) VALUES
('AR-0001', 'PS5', 2);

INSERT IGNORE INTO arriendos_juego (codigo, titulo, categoria) VALUES
('AR-0002', 'Elden Ring Shadow', 'Estreno');
