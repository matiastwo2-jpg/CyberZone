-- =====================================================
-- CyberZone - Script de base de datos (MySQL 8)
-- Integrantes: Matias Sarabia - Soledad Diaz
-- =====================================================
DROP DATABASE IF EXISTS cyberzone;
CREATE DATABASE cyberzone CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE cyberzone;

-- Entidad relacionada: un cliente puede tener muchas sesiones
CREATE TABLE cliente (
    rut             VARCHAR(10)  NOT NULL,
    nombre_completo VARCHAR(80)  NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    correo          VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- Datos comunes de toda sesion (clase abstracta Sesion)
-- El costo NO se guarda porque es un valor calculado (evita redundancia, 3FN)
CREATE TABLE sesion (
    codigo         CHAR(8)     NOT NULL,
    rut_cliente    VARCHAR(10) NOT NULL,
    tipo           VARCHAR(10) NOT NULL,
    numero_puesto  INT         NOT NULL,
    fecha          DATE        NOT NULL,
    horas          INT         NOT NULL,
    estado         VARCHAR(12) NOT NULL DEFAULT 'Reservada',
    CONSTRAINT pk_sesion PRIMARY KEY (codigo),
    CONSTRAINT fk_sesion_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_sesion_tipo   CHECK (tipo IN ('GAMER', 'OFICINA', 'CONSOLA')),
    CONSTRAINT ck_sesion_puesto CHECK (numero_puesto BETWEEN 1 AND 30),
    CONSTRAINT ck_sesion_horas  CHECK (horas BETWEEN 1 AND 12),
    CONSTRAINT ck_sesion_estado CHECK (estado IN ('Reservada', 'En curso', 'Finalizada', 'Pagada'))
);

-- Datos propios de cada tipo (una tabla por subclase, relacion 1 a 1 con sesion)
CREATE TABLE sesion_gamer (
    codigo          CHAR(8)    NOT NULL,
    calidad_grafica VARCHAR(5) NOT NULL,
    audifonos       BOOLEAN    NOT NULL,
    CONSTRAINT pk_sesion_gamer PRIMARY KEY (codigo),
    CONSTRAINT fk_gamer_sesion FOREIGN KEY (codigo) REFERENCES sesion (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_gamer_calidad CHECK (calidad_grafica IN ('Media', 'Alta', 'Ultra'))
);

CREATE TABLE sesion_oficina (
    codigo        CHAR(8) NOT NULL,
    paginas_bn    INT     NOT NULL,
    paginas_color INT     NOT NULL,
    CONSTRAINT pk_sesion_oficina PRIMARY KEY (codigo),
    CONSTRAINT fk_oficina_sesion FOREIGN KEY (codigo) REFERENCES sesion (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_oficina_bn    CHECK (paginas_bn BETWEEN 0 AND 200),
    CONSTRAINT ck_oficina_color CHECK (paginas_color BETWEEN 0 AND 100)
);

CREATE TABLE sesion_consola (
    codigo       CHAR(8)     NOT NULL,
    tipo_consola VARCHAR(20) NOT NULL,
    controles    INT         NOT NULL,
    CONSTRAINT pk_sesion_consola PRIMARY KEY (codigo),
    CONSTRAINT fk_consola_sesion FOREIGN KEY (codigo) REFERENCES sesion (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_consola_tipo CHECK (tipo_consola IN ('PlayStation 5', 'Xbox Series X', 'Nintendo Switch')),
    CONSTRAINT ck_consola_controles CHECK (controles BETWEEN 1 AND 4)
);

-- ===================== Datos ficticios de prueba =====================
INSERT INTO cliente VALUES ('11111111-1', 'Camila Rojas Pérez',   '911111111', 'camila.rojas@correo.cl');
INSERT INTO cliente VALUES ('22222222-2', 'Diego Muñoz Soto',     '922222222', 'diego.munoz@correo.cl');
INSERT INTO cliente VALUES ('33333333-3', 'Valentina Castro Lagos','933333333', 'vale.castro@correo.cl');

INSERT INTO sesion VALUES ('GAM-0001', '11111111-1', 'GAMER',   5, '2026-12-11', 3, 'Reservada');
INSERT INTO sesion_gamer VALUES ('GAM-0001', 'Ultra', TRUE);

INSERT INTO sesion VALUES ('OFI-0001', '22222222-2', 'OFICINA', 15, '2026-12-11', 1, 'En curso');
INSERT INTO sesion_oficina VALUES ('OFI-0001', 20, 5);

INSERT INTO sesion VALUES ('CON-0001', '33333333-3', 'CONSOLA', 25, '2026-12-12', 2, 'Reservada');
INSERT INTO sesion_consola VALUES ('CON-0001', 'PlayStation 5', 3);
