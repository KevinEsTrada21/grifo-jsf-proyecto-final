-- =============================================================================
-- Script de Base de Datos SQLite - Estación de Servicios RUBY & BK S.A.C (JSF)
-- Proyecto Final - Desarrollo Web Integrado (UTP)
-- Incluye: esquema con restricciones, claves foráneas con ON DELETE CASCADE
--          y datos de ejemplo listos para demostración en vivo.
-- =============================================================================

PRAGMA foreign_keys = ON;

-- -----------------------------------------------------------------------------
-- 1. Catálogo de Gríferos / Operadores (integrado con API REST RENIEC)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS grifero (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  dni VARCHAR(8) NOT NULL UNIQUE CHECK (length(dni) = 8),
  nombres VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  turno_habitual VARCHAR(30) NOT NULL DEFAULT 'TURNO_1'
    CHECK (turno_habitual IN ('TURNO_1', 'TURNO_2', 'TURNO_3')),
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- -----------------------------------------------------------------------------
-- 2. Cabecera de Cierre de Turno
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cierre_turno (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  fecha TEXT NOT NULL,
  grifero VARCHAR(100) NOT NULL,
  turno VARCHAR(30) NOT NULL
    CHECK (turno IN ('TURNO_1', 'TURNO_2', 'TURNO_3')),
  precio_gasohol DECIMAL(10,2) NOT NULL DEFAULT 21.09 CHECK (precio_gasohol >= 0),
  precio_diesel DECIMAL(10,2) NOT NULL DEFAULT 24.49 CHECK (precio_diesel >= 0),
  precio_glp DECIMAL(10,2) NOT NULL DEFAULT 48.00 CHECK (precio_glp >= 0),
  balones_glp INTEGER NOT NULL DEFAULT 0 CHECK (balones_glp >= 0),
  total_soles_glp DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (total_soles_glp >= 0),
  total_galones DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (total_galones >= 0),
  venta_total DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (venta_total >= 0),
  efectivo DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (efectivo >= 0),
  digital DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (digital >= 0),
  total_recaudado DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (total_recaudado >= 0),
  diferencia DECIMAL(10,2) NOT NULL DEFAULT 0,
  estado_caja VARCHAR(30) NOT NULL
    CHECK (estado_caja IN ('CUADRADA', 'SOBRANTE', 'TOLERANCIA', 'FALTANTE')),
  bono DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (bono >= 0),
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- -----------------------------------------------------------------------------
-- 3. Detalle de Lecturas por Manguera (FK con eliminación en cascada)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS lectura_manguera (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  cierre_id INTEGER NOT NULL,
  producto VARCHAR(20) NOT NULL CHECK (producto IN ('GASOHOL', 'DIESEL')),
  codigo VARCHAR(10) NOT NULL,
  lectura_anterior DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (lectura_anterior >= 0),
  lectura_actual DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (lectura_actual >= 0),
  galones DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (galones >= 0),
  total DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (total >= 0),
  CONSTRAINT fk_lectura_cierre FOREIGN KEY (cierre_id)
    REFERENCES cierre_turno(id) ON DELETE CASCADE
);

-- =============================================================================
-- DATOS DE EJEMPLO PARA DEMOSTRACIÓN (idempotentes con INSERT OR IGNORE)
-- =============================================================================

-- Gríferos de ejemplo
INSERT OR IGNORE INTO grifero (id, dni, nombres, apellidos, turno_habitual) VALUES
  (1, '41234567', 'Carlos Alberto', 'Mendoza Quispe', 'TURNO_1'),
  (2, '42345678', 'Rosa Elena', 'Paredes Vega', 'TURNO_3'),
  (3, '43456789', 'Luis Fernando', 'Torres Salazar', 'TURNO_2'),
  (4, '44567890', 'María Fernanda', 'Flores Rojas', 'TURNO_3');

-- Cierre #1: Caja CUADRADA + Venta > S/ 3,000 => Bono ventas S/ 50.00
INSERT OR IGNORE INTO cierre_turno
  (id, fecha, grifero, turno, precio_gasohol, precio_diesel, precio_glp, balones_glp, total_soles_glp,
   total_galones, venta_total, efectivo, digital, total_recaudado, diferencia, estado_caja, bono)
VALUES
  (1, '2026-11-28', 'Carlos Alberto Mendoza Quispe', 'TURNO_1', 21.09, 24.49, 48.00, 5, 240.00,
   150.00, 3573.50, 2073.50, 1500.00, 3573.50, 0.00, 'CUADRADA', 50.00);

INSERT OR IGNORE INTO lectura_manguera (id, cierre_id, producto, codigo, lectura_anterior, lectura_actual, galones, total) VALUES
  (1, 1, 'GASOHOL', '1.1', 1000.00, 1050.00, 50.00, 1054.50),
  (2, 1, 'GASOHOL', '1.2', 2000.00, 2030.00, 30.00,  632.70),
  (3, 1, 'GASOHOL', '2.1', 1500.00, 1520.00, 20.00,  421.80),
  (4, 1, 'GASOHOL', '2.2',  800.00,  800.00,  0.00,    0.00),
  (5, 1, 'DIESEL',  '1.1',  500.00,  540.00, 40.00,  979.60),
  (6, 1, 'DIESEL',  '2.1',  300.00,  310.00, 10.00,  244.90);

-- Cierre #2: Turno NOCHE + Caja SOBRANTE (+S/ 6.60) + Venta > S/ 3,000 => Bono S/ 70.00 (50 + 20)
INSERT OR IGNORE INTO cierre_turno
  (id, fecha, grifero, turno, precio_gasohol, precio_diesel, precio_glp, balones_glp, total_soles_glp,
   total_galones, venta_total, efectivo, digital, total_recaudado, diferencia, estado_caja, bono)
VALUES
  (2, '2026-11-29', 'Rosa Elena Paredes Vega', 'TURNO_3', 21.09, 24.49, 48.00, 6, 288.00,
   160.00, 3798.40, 2300.00, 1505.00, 3805.00, 6.60, 'SOBRANTE', 70.00);

INSERT OR IGNORE INTO lectura_manguera (id, cierre_id, producto, codigo, lectura_anterior, lectura_actual, galones, total) VALUES
  (7,  2, 'GASOHOL', '1.1', 1050.00, 1120.00, 70.00, 1476.30),
  (8,  2, 'GASOHOL', '1.2', 2030.00, 2060.00, 30.00,  632.70),
  (9,  2, 'GASOHOL', '2.1', 1520.00, 1530.00, 10.00,  210.90),
  (10, 2, 'GASOHOL', '2.2',  800.00,  810.00, 10.00,  210.90),
  (11, 2, 'DIESEL',  '1.1',  540.00,  580.00, 40.00,  979.60),
  (12, 2, 'DIESEL',  '2.1',  310.00,  310.00,  0.00,    0.00);

-- Cierre #3: Turno TARDE + Dentro de TOLERANCIA (-S/ 3.50) + Venta < S/ 3,000 => Bono S/ 0.00
INSERT OR IGNORE INTO cierre_turno
  (id, fecha, grifero, turno, precio_gasohol, precio_diesel, precio_glp, balones_glp, total_soles_glp,
   total_galones, venta_total, efectivo, digital, total_recaudado, diferencia, estado_caja, bono)
VALUES
  (3, '2026-11-30', 'Luis Fernando Torres Salazar', 'TURNO_2', 21.09, 24.49, 48.00, 4, 192.00,
   100.00, 2403.00, 1399.50, 1000.00, 2399.50, -3.50, 'TOLERANCIA', 0.00);

INSERT OR IGNORE INTO lectura_manguera (id, cierre_id, producto, codigo, lectura_anterior, lectura_actual, galones, total) VALUES
  (13, 3, 'GASOHOL', '1.1', 1120.00, 1170.00, 50.00, 1054.50),
  (14, 3, 'GASOHOL', '1.2', 2060.00, 2080.00, 20.00,  421.80),
  (15, 3, 'GASOHOL', '2.1', 1530.00, 1530.00,  0.00,    0.00),
  (16, 3, 'GASOHOL', '2.2',  810.00,  810.00,  0.00,    0.00),
  (17, 3, 'DIESEL',  '1.1',  580.00,  610.00, 30.00,  734.70),
  (18, 3, 'DIESEL',  '2.1',  310.00,  310.00,  0.00,    0.00);

-- Cierre #4: Turno NOCHE + FALTANTE DESCUADRADO (-S/ 25.00 > S/ 5.00) => Bonos anulados S/ 0.00
INSERT OR IGNORE INTO cierre_turno
  (id, fecha, grifero, turno, precio_gasohol, precio_diesel, precio_glp, balones_glp, total_soles_glp,
   total_galones, venta_total, efectivo, digital, total_recaudado, diferencia, estado_caja, bono)
VALUES
  (4, '2026-12-01', 'María Fernanda Flores Rojas', 'TURNO_3', 21.09, 24.49, 48.00, 3, 144.00,
   170.00, 3865.30, 2340.30, 1500.00, 3840.30, -25.00, 'FALTANTE', 0.00);

INSERT OR IGNORE INTO lectura_manguera (id, cierre_id, producto, codigo, lectura_anterior, lectura_actual, galones, total) VALUES
  (19, 4, 'GASOHOL', '1.1', 1170.00, 1250.00, 80.00, 1687.20),
  (20, 4, 'GASOHOL', '1.2', 2080.00, 2110.00, 30.00,  632.70),
  (21, 4, 'GASOHOL', '2.1', 1530.00, 1550.00, 20.00,  421.80),
  (22, 4, 'GASOHOL', '2.2',  810.00,  810.00,  0.00,    0.00),
  (23, 4, 'DIESEL',  '1.1',  610.00,  640.00, 30.00,  734.70),
  (24, 4, 'DIESEL',  '2.1',  310.00,  320.00, 10.00,  244.90);
