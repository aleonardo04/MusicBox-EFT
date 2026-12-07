SET NAMES utf8mb4;

DROP DATABASE IF EXISTS musicbox;
CREATE DATABASE musicbox CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE musicbox;

CREATE TABLE proveedor (
    id       INT          NOT NULL AUTO_INCREMENT,
    nombre   VARCHAR(100) NOT NULL,
    correo   VARCHAR(100) NOT NULL,
    telefono VARCHAR(9)   NOT NULL,
    CONSTRAINT pk_proveedor PRIMARY KEY (id),
    CONSTRAINT uq_proveedor_correo UNIQUE (correo)
);

CREATE TABLE productos (
    codigo              VARCHAR(8)   NOT NULL,
    tipo                VARCHAR(10)  NOT NULL,
    titulo              VARCHAR(100) NOT NULL,
    artista             VARCHAR(100) NOT NULL,
    precio_base         DOUBLE       NOT NULL,
    estado              VARCHAR(30)  NOT NULL,
    id_proveedor        INT          NOT NULL,
    cantidad_discos     INT          NOT NULL,
    cantidad_canciones  INT          NULL,
    velocidad_rpm       INT          NULL,
    CONSTRAINT pk_productos PRIMARY KEY (codigo),
    CONSTRAINT ck_producto_tipo CHECK (tipo IN ('CD', 'Vinilo')),
    CONSTRAINT ck_producto_precio CHECK (precio_base BETWEEN 1000 AND 200000),
    CONSTRAINT ck_producto_estado CHECK (estado IN ('Pendiente de recepción', 'Disponible', 'Vendido')),
    CONSTRAINT ck_producto_discos CHECK (cantidad_discos BETWEEN 1 AND 3),
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (id_proveedor) REFERENCES proveedor (id)
);

INSERT INTO proveedor (nombre, correo, telefono) VALUES ('EMI / Parlophone Chile', 'contacto@parlophone.cl', '912345678');
INSERT INTO proveedor (nombre, correo, telefono) VALUES ('Universal Music Chile', 'ventas@universalmusic.cl', '987654321');
INSERT INTO proveedor (nombre, correo, telefono) VALUES ('Sony Music Chile', 'distribucion@sonymusic.cl', '955667788');
INSERT INTO proveedor (nombre, correo, telefono) VALUES ('XL Recordings Chile', 'pedidos@xlrecordings.cl', '944332211');
INSERT INTO proveedor (nombre, correo, telefono) VALUES ('Warner Music Chile', 'catalogo@warnermusic.cl', '977889900');

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0001', 'CD', 'OK Computer', 'Radiohead', 14990, 'Disponible', 1, 1, 12, NULL);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0002', 'CD', 'Nevermind', 'Nirvana', 13500, 'Disponible', 2, 1, 13, NULL);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0003', 'CD', 'Corazones', 'Los Prisioneros', 11990, 'Pendiente de recepción', 1, 1, 9, NULL);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0004', 'CD', 'Mellon Collie and the Infinite Sadness', 'The Smashing Pumpkins', 22000, 'Disponible', 4, 2, 28, NULL);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0005', 'CD', 'Future Nostalgia', 'Dua Lipa', 15990, 'Vendido', 5, 1, 11, NULL);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0006', 'Vinilo', 'In Rainbows', 'Radiohead', 32000, 'Disponible', 4, 1, NULL, 33);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0007', 'Vinilo', 'Canción Animal', 'Soda Stereo', 29990, 'Disponible', 3, 1, NULL, 33);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0008', 'Vinilo', 'La Voz de los 80', 'Los Prisioneros', 27500, 'Pendiente de recepción', 1, 1, NULL, 33);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0009', 'Vinilo', 'In Utero', 'Nirvana', 34990, 'Disponible', 2, 2, NULL, 45);

INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm)
VALUES ('MUS-0010', 'Vinilo', 'Addison', 'Addison Rae', 31000, 'Vendido', 5, 1, NULL, 33);
