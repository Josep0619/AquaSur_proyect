CREATE DATABASE IF NOT EXISTS aquasur CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE aquasur;
CREATE TABLE IF NOT EXISTS cliente (
  rut VARCHAR(10) NOT NULL PRIMARY KEY,
  nombres VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  telefono VARCHAR(30) NOT NULL,
  correo VARCHAR(254) NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS orden_servicio (
  codigo VARCHAR(30) NOT NULL PRIMARY KEY,
  cliente_rut VARCHAR(10) NOT NULL,
  fecha_ingreso DATE NOT NULL,
  tipo ENUM('PESO','SECO') NOT NULL,
  modalidad ENUM('NORMAL','EXPRES') NOT NULL,
  estado ENUM('PENDIENTE','ENTREGADA') NOT NULL DEFAULT 'PENDIENTE',
  CONSTRAINT fk_orden_cliente FOREIGN KEY (cliente_rut) REFERENCES cliente(rut) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS lavado_peso (
  codigo_orden VARCHAR(30) PRIMARY KEY,
  kilos DECIMAL(10,3) NOT NULL,
  CONSTRAINT fk_peso_orden FOREIGN KEY (codigo_orden) REFERENCES orden_servicio(codigo) ON DELETE CASCADE,
  CONSTRAINT ck_peso CHECK (kilos >= 1)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS lavado_seco (
  codigo_orden VARCHAR(30) PRIMARY KEY,
  categoria ENUM('CAMISA','PANTALON','CHAQUETA','ABRIGO') NOT NULL,
  cantidad INT NOT NULL,
  CONSTRAINT fk_seco_orden FOREIGN KEY (codigo_orden) REFERENCES orden_servicio(codigo) ON DELETE CASCADE,
  CONSTRAINT ck_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB;
