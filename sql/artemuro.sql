CREATE
DATABASE IF NOT EXISTS artemuro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE
artemuro;

DROP TABLE IF EXISTS ordenes;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS tipos_orden;

CREATE TABLE tipos_orden
(
    id_tipo     INT PRIMARY KEY,
    descripcion VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE clientes
(
    id     INT PRIMARY KEY AUTO_INCREMENT,
    codigo VARCHAR(8)   NOT NULL UNIQUE,
    nombre VARCHAR(80)  NOT NULL,
    correo VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE ordenes
(
    id          INT PRIMARY KEY AUTO_INCREMENT,
    codigo      VARCHAR(8)   NOT NULL UNIQUE,
    descripcion VARCHAR(200) NOT NULL,
    sectores    INT          NOT NULL,
    estado      VARCHAR(12)  NOT NULL DEFAULT 'Pendiente',
    id_cliente  INT          NOT NULL,
    id_tipo     INT          NOT NULL,
    metros2     DECIMAL(6, 2) NULL,
    superficie  VARCHAR(10) NULL,
    material    VARCHAR(10) NULL,
    acabado     VARCHAR(12) NULL,
    CONSTRAINT fk_ordenes_cliente FOREIGN KEY (id_cliente) REFERENCES clientes (id),
    CONSTRAINT fk_ordenes_tipo FOREIGN KEY (id_tipo) REFERENCES tipos_orden (id_tipo),
    CONSTRAINT chk_sectores CHECK (sectores BETWEEN 1 AND 100),
    CONSTRAINT chk_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT chk_metros2 CHECK (metros2 IS NULL OR metros2 BETWEEN 1 AND 500),
    CONSTRAINT chk_superficie CHECK (superficie IS NULL OR superficie IN ('Lisa', 'Rugosa')),
    CONSTRAINT chk_material CHECK (material IS NULL OR material IN ('Papel', 'PVC')),
    CONSTRAINT chk_acabado CHECK (acabado IS NULL OR acabado IN ('Mate', 'Brillante')),
    CONSTRAINT chk_datos_tipo CHECK (
        (id_tipo = 1 AND metros2 IS NOT NULL AND superficie IS NOT NULL AND material IS NULL AND acabado IS NULL)
            OR
        (id_tipo = 2 AND material IS NOT NULL AND acabado IS NOT NULL AND metros2 IS NULL AND superficie IS NULL)
        )
) ENGINE=InnoDB;

INSERT INTO tipos_orden(id_tipo, descripcion)
VALUES (1, 'Pintura'),
       (2, 'Vinilo');

-- Datos ficticios de prueba -----
INSERT INTO clientes(codigo, nombre, correo)
VALUES ('ENT-0001', 'Camila Rojas', 'camila.rojas@correo.cl'),
       ('ENT-0002', 'Diego Fuentes', 'diego.fuentes@correo.cl');

INSERT INTO ordenes(codigo, descripcion, sectores, estado, id_cliente, id_tipo, metros2, superficie, material, acabado)
VALUES ('MUR-0001', 'Mural living', 2, 'Pendiente', 1, 1, 10, 'Rugosa', NULL, NULL),
       ('MUR-0002', 'Vinilo fachada', 3, 'En proceso', 2, 2, NULL, NULL, 'PVC', 'Brillante');

-- Verificación de los datos de prueba---

SELECT o.codigo, c.nombre AS cliente, t.descripcion AS tipo, o.estado
FROM ordenes o
         JOIN clientes c ON o.id_cliente = c.id
         JOIN tipos_orden t ON o.id_tipo = t.id_tipo;



