-- =========================================================================
-- TALLER FEM - FONDO DE EMPLEADOS (SENA CIMM - ADSO)
-- Base de datos MySQL (http://localhost:8080/fem | MySQL localhost:3307)
-- =========================================================================

DROP DATABASE IF EXISTS fem;
CREATE DATABASE fem CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fem;

CREATE TABLE cargo (
  id_cargo INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(50) NOT NULL UNIQUE,
  salario DECIMAL(12,2) NOT NULL
);

CREATE TABLE empleado (
  id_empleado INT AUTO_INCREMENT PRIMARY KEY,
  documento VARCHAR(15) NOT NULL UNIQUE,
  nombres VARCHAR(60) NOT NULL,
  apellidos VARCHAR(60) NOT NULL,
  celular VARCHAR(15) NOT NULL UNIQUE,
  correo VARCHAR(80),
  direccion VARCHAR(120),
  fecha_nacimiento DATE NOT NULL,
  cargo_id INT NOT NULL,
  salario DECIMAL(12,2) NOT NULL,
  activo BOOLEAN DEFAULT TRUE,
  CONSTRAINT fk_emp_cargo FOREIGN KEY (cargo_id) REFERENCES cargo(id_cargo)
);

CREATE TABLE tipo_prestamo (
  id_tipo INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(30) NOT NULL UNIQUE,
  monto_max DECIMAL(12,2) NOT NULL,
  plazo_max INT NOT NULL,
  tasa DECIMAL(5,2) NOT NULL
);

CREATE TABLE prestamo (
  id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
  id_empleado INT NOT NULL,
  id_tipo INT NOT NULL,
  monto DECIMAL(12,2) NOT NULL,
  plazo_meses INT NOT NULL,
  tasa DECIMAL(5,2) NOT NULL,
  cuota_mensual DECIMAL(12,2) NOT NULL,
  descuenta_nomina BOOLEAN DEFAULT TRUE,
  estado VARCHAR(15) NOT NULL DEFAULT 'solicitado',
  fecha_solicitud DATE NOT NULL,
  CONSTRAINT fk_pre_emp FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado),
  CONSTRAINT fk_pre_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_prestamo(id_tipo)
);

-- TAREA 1: Tablas afiliacion, plan_pago, firma, descuento_nomina y soporte auditoría
CREATE TABLE afiliacion (
  id_afiliacion INT AUTO_INCREMENT PRIMARY KEY,
  id_empleado INT NOT NULL UNIQUE,
  fecha_afiliacion DATE NOT NULL,
  aporte_mensual DECIMAL(12,2) NOT NULL,
  saldo_ahorro DECIMAL(12,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_afi_emp FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado)
);

CREATE TABLE plan_pago (
  id_plan INT AUTO_INCREMENT PRIMARY KEY,
  id_prestamo INT NOT NULL,
  numero INT NOT NULL,
  valor DECIMAL(12,2) NOT NULL,
  interes DECIMAL(12,2) NOT NULL,
  abono DECIMAL(12,2) NOT NULL,
  saldo DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_plan_pre FOREIGN KEY (id_prestamo) REFERENCES prestamo(id_prestamo)
);

CREATE TABLE firma (
  id_firma INT AUTO_INCREMENT PRIMARY KEY,
  doc_tipo VARCHAR(20) NOT NULL,
  referencia_id INT NOT NULL,
  firmante VARCHAR(15) NOT NULL,
  firmante_nombre VARCHAR(120) NOT NULL,
  celular_destino VARCHAR(15) NOT NULL,
  codigo_otp VARCHAR(6) NOT NULL,
  enviado_el DATETIME NOT NULL,
  firmado_el DATETIME NULL,
  intentos_fallidos INT NOT NULL DEFAULT 0,
  estado VARCHAR(12) NOT NULL DEFAULT 'pendiente'
);

CREATE TABLE actualizacion_datos (
  id_actualizacion INT AUTO_INCREMENT PRIMARY KEY,
  id_empleado INT NOT NULL,
  datos_nuevos_json TEXT NOT NULL,
  estado VARCHAR(15) NOT NULL DEFAULT 'pendiente',
  creado_el DATETIME NOT NULL,
  CONSTRAINT fk_act_emp FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado)
);

CREATE TABLE descuento_nomina (
  id_descuento INT AUTO_INCREMENT PRIMARY KEY,
  id_empleado INT NOT NULL,
  id_prestamo INT NULL,
  periodo VARCHAR(7) NOT NULL,
  concepto VARCHAR(80) NOT NULL,
  valor DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_desc_emp FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado),
  CONSTRAINT fk_desc_pre FOREIGN KEY (id_prestamo) REFERENCES prestamo(id_prestamo)
);

CREATE TABLE whatsapp_log (
  id INT AUTO_INCREMENT PRIMARY KEY,
  celular VARCHAR(15) NOT NULL,
  mensaje TEXT NOT NULL,
  codigo VARCHAR(6) NOT NULL,
  fecha DATETIME NOT NULL
);

-- TAREA 2: Datos semilla (tipos de préstamo, cargos, 6 empleados y afiliaciones iniciales)
INSERT INTO tipo_prestamo (nombre, monto_max, plazo_max, tasa) VALUES
('Vehiculo', 80000000, 60, 1.2),
('Libre', 20000000, 36, 1.8),
('Educativo', 15000000, 48, 0.9),
('Libranza', 10000000, 24, 1.5);

INSERT INTO cargo (nombre, salario) VALUES
('Ingeniero de Software Senior', 7500000),
('Analista de Datos', 5200000),
('Gerente del Fondo', 9500000),
('Especialista de Soporte Cloud', 4400000),
('Coordinador Administrativo', 3800000);

INSERT INTO empleado (documento, nombres, apellidos, celular, correo, direccion, fecha_nacimiento, cargo_id, salario) VALUES
('1049612345', 'Carlos Andrés', 'Gómez Pérez', '3104567890', 'carlos.gomez@fem-empresa.com', 'Calle 15 # 10-24, Sogamoso', '1991-04-18', 1, 7500000),
('1049623456', 'Laura Sofía', 'Martínez Rojas', '3115678901', 'laura.martinez@fem-empresa.com', 'Carrera 11 # 22-40, Duitama', '1994-09-12', 2, 5200000),
('52890123', 'Marta Lucía', 'Cárdenas Ruiz', '3209876543', 'gerencia@fem-empresa.com', 'Av. Oriental # 8-15, Tunja', '1983-02-25', 3, 9500000),
('1049634567', 'Diego Fernando', 'Torres Vargas', '3126789012', 'diego.torres@fem-empresa.com', 'Calle 7 # 14-33, Sogamoso', '1996-11-03', 4, 4400000),
('1049645678', 'Valentina', 'Herrera Díaz', '3137890123', 'valentina.herrera@fem-empresa.com', 'Carrera 9 # 18-05, Sogamoso', '1995-06-30', 5, 3800000),
('1049656789', 'Jorge Enrique', 'Salazar Moreno', '3148901234', 'jorge.salazar@fem-empresa.com', 'Calle 20 # 5-19, Paipa', '1989-12-14', 1, 7500000);

INSERT INTO afiliacion (id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro) VALUES
(1, '2025-01-15', 350000, 4200000),
(2, '2025-03-10', 250000, 2750000),
(4, '2025-06-01', 200000, 1800000);

-- =========================================================================
-- SECCIÓN 6.2: CONSULTAS REQUERIDAS POR EL TALLER
-- =========================================================================

-- 1. Listar los empleados con el total de sus cuotas mensuales y el porcentaje que representan de su salario
SELECT e.id_empleado, e.documento, CONCAT(e.nombres, ' ', e.apellidos) AS empleado,
       e.salario, COALESCE(SUM(p.cuota_mensual), 0) AS total_cuotas,
       ROUND((COALESCE(SUM(p.cuota_mensual), 0) / e.salario) * 100, 2) AS porcentaje_salario
FROM empleado e
LEFT JOIN prestamo p ON e.id_empleado = p.id_empleado AND p.estado IN ('aprobado', 'en_pago')
GROUP BY e.id_empleado;

-- 2. Obtener el total de descuentos por nómina de un período, por empleado
SELECT d.periodo, e.documento, CONCAT(e.nombres, ' ', e.apellidos) AS empleado,
       SUM(d.valor) AS total_descontado
FROM descuento_nomina d
INNER JOIN empleado e ON d.id_empleado = e.id_empleado
WHERE d.periodo = '2026-12'
GROUP BY d.periodo, e.id_empleado;

-- 3. Listar los préstamos aprobados (con las dos firmas) y los que están pendientes de firma
SELECT p.id_prestamo, CONCAT(e.nombres, ' ', e.apellidos) AS solicitante,
       tp.nombre AS tipo_prestamo, p.monto, p.cuota_mensual, p.estado,
       COUNT(CASE WHEN f.estado = 'firmado' THEN 1 END) AS firmas_completadas
FROM prestamo p
INNER JOIN empleado e ON p.id_empleado = e.id_empleado
INNER JOIN tipo_prestamo tp ON p.id_tipo = tp.id_tipo
LEFT JOIN firma f ON f.doc_tipo = 'prestamo' AND f.referencia_id = p.id_prestamo
GROUP BY p.id_prestamo;

-- 4. Calcular el total recaudado por tipo de préstamo
SELECT tp.nombre AS tipo_prestamo, COALESCE(SUM(d.valor), 0) AS total_recaudado
FROM tipo_prestamo tp
LEFT JOIN prestamo p ON tp.id_tipo = p.id_tipo
LEFT JOIN descuento_nomina d ON p.id_prestamo = d.id_prestamo
GROUP BY tp.id_tipo, tp.nombre;
