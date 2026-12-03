-- BiciLog - Script de creaciÃ³n de la base de datos
DROP SCHEMA IF EXISTS bicilog;
CREATE SCHEMA bicilog DEFAULT CHARACTER SET utf8mb4;
USE bicilog;

CREATE TABLE REMITENTE (
  codigo  VARCHAR(8)   NOT NULL,
  nombre  VARCHAR(100) NOT NULL,
  correo  VARCHAR(100) NOT NULL,
  PRIMARY KEY (codigo),
  UNIQUE (correo),
  CONSTRAINT chk_rem_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$'),
  CONSTRAINT chk_rem_correo CHECK (correo LIKE '%_@_%._%')
) ENGINE = InnoDB;

CREATE TABLE ORDEN_ENVIO (
  codigo           VARCHAR(8)   NOT NULL,
  descripcion      VARCHAR(100) NOT NULL,
  cantidad_envios  INT          NOT NULL,
  estado           VARCHAR(20)  NOT NULL,
  tipo             VARCHAR(20)  NOT NULL,
  REMITENTE_codigo VARCHAR(8)   NOT NULL,
  PRIMARY KEY (codigo),
  CONSTRAINT fk_orden_remitente FOREIGN KEY (REMITENTE_codigo)
    REFERENCES REMITENTE (codigo),
  CONSTRAINT chk_orden_codigo   CHECK (codigo REGEXP '^ENV-[0-9]{4}$'),
  CONSTRAINT chk_orden_cantidad CHECK (cantidad_envios BETWEEN 1 AND 100),
  CONSTRAINT chk_orden_estado   CHECK (estado IN ('Pendiente','En proceso','Finalizada')),
  CONSTRAINT chk_orden_tipo     CHECK (tipo IN ('DOCUMENTO','PAQUETE'))
) ENGINE = InnoDB;

CREATE TABLE ENVIO_DOCUMENTO (
  codigo    VARCHAR(8)  NOT NULL,
  kilometro INT         NOT NULL,
  prioridad VARCHAR(20) NOT NULL,
  PRIMARY KEY (codigo),
  CONSTRAINT fk_doc_orden FOREIGN KEY (codigo)
    REFERENCES ORDEN_ENVIO (codigo) ON DELETE CASCADE,
  CONSTRAINT chk_doc_km        CHECK (kilometro BETWEEN 1 AND 500),
  CONSTRAINT chk_doc_prioridad CHECK (prioridad IN ('NORMAL','URGENTE'))
) ENGINE = InnoDB;

CREATE TABLE ENVIO_PAQUETE (
  codigo     VARCHAR(8)  NOT NULL,
  tamano     VARCHAR(20) NOT NULL,
  proteccion VARCHAR(20) NOT NULL,
  PRIMARY KEY (codigo),
  CONSTRAINT fk_paq_orden FOREIGN KEY (codigo)
    REFERENCES ORDEN_ENVIO (codigo) ON DELETE CASCADE,
  CONSTRAINT chk_paq_tamano     CHECK (tamano IN ('PEQUENO','MEDIANO')),
  CONSTRAINT chk_paq_proteccion CHECK (proteccion IN ('SIMPLE','REFORZADA'))
) ENGINE = InnoDB;

-- Datos de prueba
INSERT INTO REMITENTE VALUES
  ('ENT-0001','Ana Rojas','ana.rojas@correo.cl'),
  ('ENT-0002','Pedro Soto','pedro.soto@correo.cl');

INSERT INTO ORDEN_ENVIO VALUES
  ('ENV-0001','Contratos notariales',2,'Pendiente','DOCUMENTO','ENT-0001'),
  ('ENV-0002','Caja de repuestos',1,'En proceso','PAQUETE','ENT-0002'),
  ('ENV-0003','Facturas mensuales',5,'Finalizada','DOCUMENTO','ENT-0002');

INSERT INTO ENVIO_DOCUMENTO VALUES
  ('ENV-0001',12,'URGENTE'),
  ('ENV-0003',4,'NORMAL');

INSERT INTO ENVIO_PAQUETE VALUES
  ('ENV-0002','MEDIANO','REFORZADA');

INSERT INTO REMITENTE VALUES
  ('ENT-0003','Camila Fuentes','camila.fuentes@correo.cl');

INSERT INTO ORDEN_ENVIO VALUES
  ('ENV-0004','Sobres con cheques',3,'Pendiente','DOCUMENTO','ENT-0003'),
  ('ENV-0005','Libros usados',2,'Pendiente','PAQUETE','ENT-0001'),
  ('ENV-0006','Planos de arquitectura',1,'En proceso','DOCUMENTO','ENT-0001'),
  ('ENV-0007','Notebook reparado',1,'Pendiente','PAQUETE','ENT-0003'),
  ('ENV-0008','Ropa para donación',4,'Finalizada','PAQUETE','ENT-0002'),
  ('ENV-0009','Certificados médicos',6,'Pendiente','DOCUMENTO','ENT-0002'),
  ('ENV-0010','Repuestos de bicicleta',2,'En proceso','PAQUETE','ENT-0003');

INSERT INTO ENVIO_DOCUMENTO VALUES
  ('ENV-0004',25,'NORMAL'),
  ('ENV-0006',8,'URGENTE'),
  ('ENV-0009',40,'NORMAL');

INSERT INTO ENVIO_PAQUETE VALUES
  ('ENV-0005','PEQUENO','SIMPLE'),
  ('ENV-0007','MEDIANO','REFORZADA'),
  ('ENV-0008','PEQUENO','SIMPLE'),
  ('ENV-0010','PEQUENO','REFORZADA');