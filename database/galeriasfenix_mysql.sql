
CREATE DATABASE IF NOT EXISTS galeriasfenix
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE galeriasfenix;

-- =============================================
-- 1. ROLES
-- =============================================

CREATE TABLE roles (
    rol_id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    descripcion VARCHAR(150)
);

INSERT INTO roles (nombre, descripcion) VALUES
('ADMINISTRADOR', 'Administra la asociación'),
('PROPIETARIO', 'Propietario de puestos comerciales');


-- =============================================
-- 2. USUARIOS
-- Datos personales y credenciales en una sola tabla
-- =============================================

CREATE TABLE usuarios (
    usuario_id INT AUTO_INCREMENT PRIMARY KEY,
    nombres VARCHAR(100),
    apellidos VARCHAR(100),
    tipo_documento VARCHAR(20),
    numero_documento VARCHAR(20) UNIQUE,
    telefono VARCHAR(20),
    correo VARCHAR(120),
    direccion VARCHAR(200),

    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,

    rol_id INT NOT NULL,
    estado ENUM('ACTIVO', 'INACTIVO') DEFAULT 'ACTIVO',
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso DATETIME NULL,

    CONSTRAINT fk_usuarios_roles
        FOREIGN KEY (rol_id) REFERENCES roles(rol_id)
);


-- =============================================
-- 3. PUESTOS
-- usuario_id representa al propietario actual
-- NULL significa puesto desocupado
-- =============================================

CREATE TABLE puestos (
    puesto_id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    descripcion VARCHAR(150),
    ubicacion VARCHAR(150),

    usuario_id INT NULL,

    estado ENUM('OCUPADO', 'DESOCUPADO') DEFAULT 'DESOCUPADO',
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP,
    observaciones TEXT,

    CONSTRAINT fk_puestos_usuarios
        FOREIGN KEY (usuario_id) REFERENCES usuarios(usuario_id)
);


-- =============================================
-- 4. HISTORIAL DE PROPIETARIOS
-- Conserva los cambios de propietario
-- =============================================

CREATE TABLE historial_propietarios_puesto (
    historial_id INT AUTO_INCREMENT PRIMARY KEY,
    puesto_id INT NOT NULL,
    usuario_id INT NOT NULL,

    fecha_inicio DATETIME NOT NULL,
    fecha_fin DATETIME NULL,

    usuario_registro_id INT NOT NULL,
    observacion VARCHAR(250),

    CONSTRAINT fk_historial_puesto
        FOREIGN KEY (puesto_id) REFERENCES puestos(puesto_id),

    CONSTRAINT fk_historial_propietario
        FOREIGN KEY (usuario_id) REFERENCES usuarios(usuario_id),

    CONSTRAINT fk_historial_registro
        FOREIGN KEY (usuario_registro_id) REFERENCES usuarios(usuario_id)
);


-- =============================================
-- 5. MOTIVOS DE COBRO
-- Catálogo dinámico de conceptos y precios
-- =============================================

CREATE TABLE motivos_cobro (
    motivo_cobro_id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(250),
    precio_sugerido DECIMAL(10,2) NOT NULL,
    estado ENUM('ACTIVO', 'INACTIVO') DEFAULT 'ACTIVO',
    usuario_creacion_id INT NOT NULL,
    fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_motivos_usuario
        FOREIGN KEY (usuario_creacion_id) REFERENCES usuarios(usuario_id)
);


-- =============================================
-- 6. CARGOS
-- Cada cargo pertenece a un propietario
-- y conserva el puesto que lo originó
-- =============================================

CREATE TABLE cargos (
    cargo_id INT AUTO_INCREMENT PRIMARY KEY,

    usuario_id INT NOT NULL,
    puesto_id INT NOT NULL,
    motivo_cobro_id INT NOT NULL,

    descripcion VARCHAR(250) NOT NULL,
    monto DECIMAL(10,2) NOT NULL,

    fecha_cargo DATETIME DEFAULT CURRENT_TIMESTAMP,

    estado ENUM('PENDIENTE', 'PAGADO')
        DEFAULT 'PENDIENTE',

    usuario_genero_id INT NOT NULL,
    observaciones TEXT,

    CONSTRAINT fk_cargos_propietario
        FOREIGN KEY (usuario_id) REFERENCES usuarios(usuario_id),

    CONSTRAINT fk_cargos_puesto
        FOREIGN KEY (puesto_id) REFERENCES puestos(puesto_id),

    CONSTRAINT fk_cargos_motivo
        FOREIGN KEY (motivo_cobro_id)
        REFERENCES motivos_cobro(motivo_cobro_id),

    CONSTRAINT fk_cargos_generador
        FOREIGN KEY (usuario_genero_id) REFERENCES usuarios(usuario_id),

    CONSTRAINT chk_cargos_monto CHECK (monto > 0)
);


-- =============================================
-- 7. PAGOS
-- Un pago pertenece a un único propietario
-- =============================================

CREATE TABLE pagos (
    pago_id INT AUTO_INCREMENT PRIMARY KEY,

    numero_comprobante VARCHAR(30) NOT NULL UNIQUE,

    usuario_id INT NOT NULL,

    fecha_pago DATETIME DEFAULT CURRENT_TIMESTAMP,

    metodo_pago ENUM(
        'EFECTIVO',
        'TRANSFERENCIA',
        'DEPOSITO',
        'OTRO'
    ) NOT NULL,

    monto_total DECIMAL(10,2) NOT NULL,

    numero_operacion VARCHAR(100),

    observaciones TEXT,

    usuario_registro_id INT NOT NULL,

    CONSTRAINT fk_pagos_propietario
        FOREIGN KEY (usuario_id) REFERENCES usuarios(usuario_id),

    CONSTRAINT fk_pagos_registro
        FOREIGN KEY (usuario_registro_id) REFERENCES usuarios(usuario_id),

    CONSTRAINT chk_pagos_monto CHECK (monto_total > 0)
);


-- =============================================
-- 8. DETALLES DE PAGO
-- Cada detalle corresponde a un cargo completo
-- Un cargo solo puede pagarse una vez
-- =============================================

CREATE TABLE pago_detalles (
    pago_detalle_id INT AUTO_INCREMENT PRIMARY KEY,

    pago_id INT NOT NULL,
    cargo_id INT NOT NULL,

    monto_pagado DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_detalles_pago
        FOREIGN KEY (pago_id) REFERENCES pagos(pago_id),

    CONSTRAINT fk_detalles_cargo
        FOREIGN KEY (cargo_id) REFERENCES cargos(cargo_id),

    CONSTRAINT uq_detalle_cargo UNIQUE (cargo_id),

    CONSTRAINT chk_detalle_monto CHECK (monto_pagado > 0)
);


-- =============================================
-- ÍNDICES ADICIONALES
-- =============================================

CREATE INDEX idx_puestos_usuario
    ON puestos(usuario_id);

CREATE INDEX idx_cargos_usuario_estado
    ON cargos(usuario_id, estado);

CREATE INDEX idx_cargos_fecha
    ON cargos(fecha_cargo);

CREATE INDEX idx_pagos_usuario_fecha
    ON pagos(usuario_id, fecha_pago);

CREATE INDEX idx_historial_puesto
    ON historial_propietarios_puesto(puesto_id);

CREATE INDEX idx_detalles_pago
    ON pago_detalles(pago_id);
