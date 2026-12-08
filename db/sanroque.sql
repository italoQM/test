-- =====================================================================
-- San Roque S.A. - Esquema y datos de ejemplo (PostgreSQL)
-- Ejecutar conectado a la base "sanroque" (ver README).
-- Los usuarios de prueba los crea la aplicacion al iniciar (BCrypt).
-- =====================================================================
DROP TABLE IF EXISTS detalle_devolucion, devolucion, detalle_guia, guia_despacho,
  orden_produccion, stock_tienda, stock_planta, detalle_pedido, pedido,
  temporada, producto, cliente, usuario, rol CASCADE;

CREATE TABLE rol (
  id BIGSERIAL PRIMARY KEY,
  nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE usuario (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(40) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  rol_id BIGINT NOT NULL REFERENCES rol(id)
);

CREATE TABLE cliente (
  id BIGSERIAL PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  ruc VARCHAR(11),
  direccion VARCHAR(200),
  tipo VARCHAR(30) NOT NULL
);

CREATE TABLE producto (
  id BIGSERIAL PRIMARY KEY,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  nombre VARCHAR(120) NOT NULL,
  categoria VARCHAR(50) NOT NULL,
  precio NUMERIC(10,2) NOT NULL CHECK (precio >= 0),
  activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE temporada (
  id BIGSERIAL PRIMARY KEY,
  nombre VARCHAR(60) NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_fin DATE NOT NULL
);

CREATE TABLE pedido (
  id BIGSERIAL PRIMARY KEY,
  fecha TIMESTAMP NOT NULL,
  estado VARCHAR(20) NOT NULL,
  cliente_id BIGINT NOT NULL REFERENCES cliente(id),
  usuario_id BIGINT NOT NULL REFERENCES usuario(id),
  temporada_id BIGINT REFERENCES temporada(id)
);

CREATE TABLE detalle_pedido (
  id BIGSERIAL PRIMARY KEY,
  pedido_id BIGINT NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
  producto_id BIGINT NOT NULL REFERENCES producto(id),
  cantidad INTEGER NOT NULL CHECK (cantidad > 0),
  precio_unit NUMERIC(10,2) NOT NULL
);

CREATE TABLE orden_produccion (
  id BIGSERIAL PRIMARY KEY,
  producto_id BIGINT NOT NULL REFERENCES producto(id),
  cantidad INTEGER NOT NULL CHECK (cantidad > 0),
  estado VARCHAR(20) NOT NULL,
  fecha TIMESTAMP NOT NULL
);

CREATE TABLE stock_planta (
  id BIGSERIAL PRIMARY KEY,
  producto_id BIGINT NOT NULL UNIQUE REFERENCES producto(id),
  cantidad INTEGER NOT NULL CHECK (cantidad >= 0)
);

CREATE TABLE stock_tienda (
  id BIGSERIAL PRIMARY KEY,
  cliente_id BIGINT NOT NULL REFERENCES cliente(id),
  producto_id BIGINT NOT NULL REFERENCES producto(id),
  cantidad INTEGER NOT NULL CHECK (cantidad >= 0),
  UNIQUE (cliente_id, producto_id)
);

CREATE TABLE guia_despacho (
  id BIGSERIAL PRIMARY KEY,
  pedido_id BIGINT NOT NULL REFERENCES pedido(id),
  fecha TIMESTAMP NOT NULL,
  usuario_id BIGINT NOT NULL REFERENCES usuario(id)
);

CREATE TABLE detalle_guia (
  id BIGSERIAL PRIMARY KEY,
  guia_id BIGINT NOT NULL REFERENCES guia_despacho(id) ON DELETE CASCADE,
  producto_id BIGINT NOT NULL REFERENCES producto(id),
  cantidad INTEGER NOT NULL CHECK (cantidad > 0)
);

CREATE TABLE devolucion (
  id BIGSERIAL PRIMARY KEY,
  cliente_id BIGINT NOT NULL REFERENCES cliente(id),
  fecha TIMESTAMP NOT NULL,
  motivo VARCHAR(200) NOT NULL,
  usuario_id BIGINT NOT NULL REFERENCES usuario(id)
);

CREATE TABLE detalle_devolucion (
  id BIGSERIAL PRIMARY KEY,
  devolucion_id BIGINT NOT NULL REFERENCES devolucion(id) ON DELETE CASCADE,
  producto_id BIGINT NOT NULL REFERENCES producto(id),
  cantidad INTEGER NOT NULL CHECK (cantidad > 0)
);

-- ------------------------- Datos de ejemplo --------------------------
INSERT INTO rol (nombre) VALUES ('ALMACEN'),('LOGISTICA'),('VENDEDOR'),('DISTRIBUIDOR'),('PRODUCCION');

INSERT INTO cliente (nombre, ruc, direccion, tipo) VALUES
 ('Bodega Don Pepe','10456789012','Av. Balta 120, Chiclayo','BODEGA'),
 ('Distribuidora Norte SAC','20512345678','Calle Elias Aguirre 455, Chiclayo','DISTRIBUIDOR'),
 ('Minimarket La Esquina','20498765432','Jr. San Jose 330, Lambayeque','MINIMARKET'),
 ('Tienda San Roque - Chiclayo','20111111111','Av. Luis Gonzales 800, Chiclayo','TIENDA_PROPIA');

INSERT INTO producto (codigo, nombre, categoria, precio) VALUES
 ('KK-001','King Kong clasico 1 kg','KING_KONG',32.00),
 ('KK-002','King Kong clasico 500 g','KING_KONG',17.50),
 ('KK-003','King Kong de manjar blanco x12','KING_KONG',24.00),
 ('KK-004','King Kong de pina x12','KING_KONG',24.00),
 ('KK-005','King Kong de mani x12','KING_KONG',24.00),
 ('KK-006','King Kong regalo 2 kg','KING_KONG',60.00),
 ('AL-001','Alfajor de manjar x6','ALFAJOR',9.50),
 ('AL-002','Alfajor de chocolate x6','ALFAJOR',10.50);

INSERT INTO temporada (nombre, fecha_inicio, fecha_fin) VALUES
 ('Fiestas Patrias','2026-07-01','2026-07-31'),
 ('Navidad','2026-12-01','2026-12-25');

INSERT INTO stock_planta (producto_id, cantidad) SELECT id, 200 FROM producto;
UPDATE stock_planta SET cantidad = 30 WHERE producto_id = (SELECT id FROM producto WHERE codigo='AL-002');
