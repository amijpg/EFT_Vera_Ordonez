-- Ejecutar en MySQL Workbench. ATENCIÓN: recrea las tablas y elimina sus registros anteriores.
CREATE
DATABASE IF NOT EXISTS artemuro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE
artemuro;

DROP TABLE IF EXISTS viniles;
DROP TABLE IF EXISTS pinturas;
DROP TABLE IF EXISTS ordenes;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS tipos_orden;

-- Un cliente puede tener muchas órdenes (relación 1:N).
CREATE TABLE clientes
(
    id     INT PRIMARY KEY AUTO_INCREMENT,
    codigo VARCHAR(8)   NOT NULL UNIQUE,
    nombre VARCHAR(80)  NOT NULL,
    correo VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- Datos comunes de toda orden de decoración.
CREATE TABLE ordenes
(
    id          INT PRIMARY KEY AUTO_INCREMENT,
    codigo      VARCHAR(8)   NOT NULL UNIQUE,
    descripcion VARCHAR(200) NOT NULL,
    sectores    INT          NOT NULL,
    estado      VARCHAR(12)  NOT NULL DEFAULT 'Pendiente',
    tipo        VARCHAR(10)  NOT NULL,
    id_cliente  INT          NOT NULL,
    CONSTRAINT fk_ordenes_cliente FOREIGN KEY (id_cliente) REFERENCES clientes (id),
    CONSTRAINT chk_sectores CHECK (sectores BETWEEN 1 AND 100),
    CONSTRAINT chk_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT chk_tipo CHECK (tipo IN ('Pintura', 'Vinilo'))
) ENGINE=InnoDB;

-- Datos propios de una orden de pintura.
CREATE TABLE pinturas
(
    id_orden   INT PRIMARY KEY,
    metros2    DECIMAL(6, 2) NOT NULL,
    superficie VARCHAR(10)   NOT NULL,
    CONSTRAINT fk_pinturas_orden FOREIGN KEY (id_orden) REFERENCES ordenes (id) ON DELETE CASCADE,
    CONSTRAINT chk_metros2 CHECK (metros2 BETWEEN 1 AND 500),
    CONSTRAINT chk_superficie CHECK (superficie IN ('Lisa', 'Rugosa'))
) ENGINE=InnoDB;

-- Datos propios de una orden de vinilo.
CREATE TABLE viniles
(
    id_orden INT PRIMARY KEY,
    material VARCHAR(10) NOT NULL,
    acabado  VARCHAR(12) NOT NULL,
    CONSTRAINT fk_viniles_orden FOREIGN KEY (id_orden) REFERENCES ordenes (id) ON DELETE CASCADE,
    CONSTRAINT chk_material CHECK (material IN ('Papel', 'PVC')),
    CONSTRAINT chk_acabado CHECK (acabado IN ('Mate', 'Brillante'))
) ENGINE=InnoDB;

-- Datos ficticios de prueba (si desea probar el registro manual desde JavaFX, elimine estos INSERT).
INSERT INTO clientes(codigo, nombre, correo)
VALUES ('ENT-0001', 'Camila Rojas', 'camila.rojas@correo.cl'),
       ('ENT-0002', 'Diego Fuentes', 'diego.fuentes@correo.cl');

INSERT INTO ordenes(codigo, descripcion, sectores, estado, tipo, id_cliente)
VALUES ('MUR-0001', 'Mural living', 2, 'Pendiente', 'Pintura', 1),
       ('MUR-0002', 'Vinilo fachada', 3, 'En proceso', 'Vinilo', 2);

INSERT INTO pinturas(id_orden, metros2, superficie)
VALUES (1, 10, 'Rugosa');
INSERT INTO viniles(id_orden, material, acabado)
VALUES (2, 'PVC', 'Brillante');

-- Verificación de los datos de prueba.
SELECT o.codigo,
       c.nombre AS cliente,
       o.tipo,
       o.estado,
       p.metros2,
       p.superficie,
       v.material,
       v.acabado
FROM ordenes o
         JOIN clientes c ON o.id_cliente = c.id
         LEFT JOIN pinturas p ON p.id_orden = o.id
         LEFT JOIN viniles v ON v.id_orden = o.id;